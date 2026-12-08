package com.example.famaauth.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Async
    public void publishUserRegistered(Long userId, String name, String email) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("userId", userId);
            event.put("name", name);
            event.put("email", email);
            event.put("type", "REGISTERED");

            String message = objectMapper.writeValueAsString(event);


            kafkaTemplate.send(KafkaTopics.USER_REGISTERED,
                            String.valueOf(userId), // key = userId for partitioning
                            message)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Published successfully for userId={}", userId);
                        } else {
                            log.error("Failed to publish successfully for userId={}", userId, ex);
                        }
                    });

        } catch (Exception e) {
            log.error("Failed to serialize user.registered: {}", e.getMessage());
        }
    }
}