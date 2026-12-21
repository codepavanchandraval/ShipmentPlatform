package com.shipment_platform.rating_service.kafka;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Configuration
public class KafkaErrorConfig {

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> template) {
        var recover = new DeadLetterPublishingRecoverer(template, (record, ex)->new TopicPartition(record.topic()+".DLT", -1));

        var backoff = new ExponentialBackOffWithMaxRetries(3);
        backoff.setInitialInterval(500);
        backoff.setMultiplier(2.0);

        DefaultErrorHandler handler = new DefaultErrorHandler(recover, backoff);
        handler.addNotRetryableExceptions(IllegalAccessException.class);
        return handler;
    }
}
