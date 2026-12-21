package com.shipment_platform.rating_service.kafka;


import com.shipment_platform.common_events.ShipmentPlatformTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class KafkaTopicsConfig {

    @Bean
    NewTopic ratingCompleted() {
       return TopicBuilder.name(ShipmentPlatformTopics.RATING_COMPLETED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic ratingFailed() {
        return TopicBuilder.name(ShipmentPlatformTopics.RATING_FAILED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic requestedDLT(){
        return TopicBuilder.name(ShipmentPlatformTopics.RATING_REQUESTED+".DLT").partitions(1).replicas(1).build();
    }
}
