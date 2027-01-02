package com.fogsense.registry.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "processed_events")
public class ProcessedEvent {

    @Id
    @Column(name = "event_key", length = 512)
    private String eventKey;

    @Column(nullable = false)
    private Instant processedAt;

    protected ProcessedEvent() {
    }

    public ProcessedEvent(String eventKey) {
        this.eventKey = eventKey;
        this.processedAt = Instant.now();
    }

    public String getEventKey() {
        return eventKey;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }
}

