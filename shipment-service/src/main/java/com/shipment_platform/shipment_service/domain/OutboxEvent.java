package com.shipment_platform.shipment_service.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    private UUID id;

    @Column(name ="aggregated_id", nullable = false)
    private UUID aggregatedId;

    @Column(nullable = false)
    private String topic;

    @Column(name = "event_key", nullable = false)
    private String eventKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected OutboxEvent() {}

    public static OutboxEvent of(UUID eventID, UUID aggregatedId, String topic, String eventKey, String payload){
        OutboxEvent event = new OutboxEvent();
        event.id = eventID;
        event.aggregatedId = aggregatedId;
        event.topic = topic;
        event.eventKey = eventKey;
        event.payload = payload;
        event.createdAt = Instant.now();
        return event;
    }

    public void markPublished(){
        this.publishedAt = Instant.now();
    }

    public UUID getId() {return id;}
    public UUID getAggregatedId() {return aggregatedId;}
    public String getTopic() {return topic;}
    public String getEventKey() {return eventKey;}
    public String getPayload() {return payload;}
    public Instant getCreatedAt() {return createdAt;}
    public Instant getPublishedAt() {return publishedAt;}
}
