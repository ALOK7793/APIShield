package com.apishield.dto;

public class SecurityEventMessage {

    private String eventType;
    private String email;
    private String ipAddress;
    private String details;

    public SecurityEventMessage() {
    }

    public SecurityEventMessage(String eventType, String email,
                                String ipAddress, String details) {
        this.eventType = eventType;
        this.email = email;
        this.ipAddress = ipAddress;
        this.details = details;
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
}
