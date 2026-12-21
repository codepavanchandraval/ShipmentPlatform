package com.shipment_platform.shipment_service.kafka;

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
    NewTopic ratingRequested() {
        return TopicBuilder.name(ShipmentPlatformTopics.RATING_REQUESTED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic completedDLT(){
        return TopicBuilder.name(ShipmentPlatformTopics.RATING_COMPLETED+".DLT").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic failedDLT(){
        return TopicBuilder.name(ShipmentPlatformTopics.RATING_FAILED+".DLT").partitions(1).replicas(1).build();
    }
}
