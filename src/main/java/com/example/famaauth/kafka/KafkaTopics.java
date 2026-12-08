package com.example.famaauth.kafka;


public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String USER_REGISTERED     = "fama.user.registered";
    public static final String ORDER_PLACED        = "fama.order.placed";
    public static final String ORDER_STATUS_UPDATED = "fama.order.status.updated";
}
