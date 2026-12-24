package com.apishield.service;

import com.apishield.dto.SecurityEventMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class SecurityEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(SecurityEventProducer.class);

    private static final String TOPIC = "security-events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public SecurityEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public CompletableFuture<SendResult<String, String>> publishEvent(
            SecurityEventMessage event) {

        try {
            String message = objectMapper.writeValueAsString(event);

            CompletableFuture<SendResult<String, String>> future =
                    kafkaTemplate.send(
                            TOPIC,
                            event.getIpAddress(),
                            message
                    );

            return future.whenComplete((result, exception) -> {
                if (exception != null) {
                    log.error(
                            "Kafka delivery failed. Event type: {}",
                            event.getEventType(),
                            exception
                    );
                } else {
                    log.info(
                            "Kafka acknowledged event: type={}, partition={}, offset={}",
                            event.getEventType(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset()
                    );
                }
            });

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Could not convert security event to JSON", e
            );
        }
    }
}