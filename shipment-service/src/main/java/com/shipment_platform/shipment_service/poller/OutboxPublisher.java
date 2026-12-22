package com.shipment_platform.shipment_service.poller;

import com.shipment_platform.shipment_service.domain.OutboxEvent;
import com.shipment_platform.shipment_service.repo.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> template;

    public OutboxPublisher(OutboxRepository outboxRepository, KafkaTemplate<String, String> template){
        this.outboxRepository = outboxRepository;
        this.template = template;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll.interval-ms:500}")
    @Transactional
    public void publishBatch() {
        for(OutboxEvent e : outboxRepository.lockNextBatch(500)){
            try {
                template.send(e.getTopic(), e.getEventKey(), e.getPayload()).get(10, TimeUnit.SECONDS);
                e.markPublished();
            }catch (Exception exception){
                log.warn("Could not publish outbox event {}, will retry", e.getId(), exception);
                return ;
            }
        }
    }
}
