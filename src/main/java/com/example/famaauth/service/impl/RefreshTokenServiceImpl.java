package com.example.famaauth.service.impl;


import com.example.famaauth.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RedissonClient redissonClient;

    private static final String PREFIX = "refresh:";
    private static final Duration TTL = Duration.ofDays(7);

    public String generate(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = PREFIX + token;

        RBucket<String> bucket = redissonClient.getBucket(key);
        bucket.set(String.valueOf(userId), TTL);

        log.debug("Stored refresh token for userId={} ttl=7days", userId);
        return token;
    }

    public Long validate(String token) {
        String key = PREFIX + token;
        RBucket<String> bucket = redissonClient.getBucket(key);
        String userId = bucket.get();

        if (userId == null) {
            throw new RuntimeException("Refresh token not found or expired");
        }

        return Long.parseLong(userId);
    }
}
