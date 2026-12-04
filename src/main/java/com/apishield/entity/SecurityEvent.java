package com.apishield.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "security_events")
public class SecurityEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String eventType;

    @Column(length = 150)
    private String email;

    @Column(length = 50)
    private String ipAddress;

    @Column(length = 500)
    private String details;

    @Column(nullable = false)
    private Instant createdAt;

    public SecurityEvent() {
    }

    public SecurityEvent(
            String eventType,
            String email,
            String ipAddress,
            String details) {

        this.eventType = eventType;
        this.email = email;
        this.ipAddress = ipAddress;
        this.details = details;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getEventType() {
        return eventType;
    }

    public String getEmail() {
        return email;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getDetails() {
        return details;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
