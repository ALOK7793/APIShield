package com.apishield.service;


import com.apishield.dto.SecurityEventMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class SecurityEventConsumer {

    private final SecurityAuditService securityAuditService;
    private final ObjectMapper objectMapper;

    public SecurityEventConsumer(
            SecurityAuditService securityAuditService,
            ObjectMapper objectMapper) {

        this.securityAuditService = securityAuditService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "security-events",
            groupId = "apishield-audit-consumer"
    )
    public void consumeEvent(String message) {

        try {
            SecurityEventMessage event =
                    objectMapper.readValue(message, SecurityEventMessage.class);

            securityAuditService.logEvent(
                    event.getEventType(),
                    event.getEmail(),
                    event.getIpAddress(),
                    event.getDetails()
            );

            System.out.println("Security event saved to PostgreSQL: " + message);

        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Invalid security event JSON: " + message, e);
        }
    }
}
