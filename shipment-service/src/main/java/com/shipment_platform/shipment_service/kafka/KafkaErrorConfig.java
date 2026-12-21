package com.shipment_platform.shipment_service.kafka;

import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.internals.Topic;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Configuration
public class KafkaErrorConfig {

    DefaultErrorHandler kafkaErrorHandling(KafkaTemplate<String, String> template) {
        var recover =  new DeadLetterPublishingRecoverer(template , (record, ex) -> new TopicPartition(record.topic()+".DLT", -1));

        var backoff  = new ExponentialBackOffWithMaxRetries(3);
        backoff.setMultiplier(2.0);
        backoff.setInitialInterval(500);

        DefaultErrorHandler handler = new DefaultErrorHandler(recover, backoff);
        handler.addNotRetryableExceptions(IllegalAccessException.class);
        return handler;
    }
}
