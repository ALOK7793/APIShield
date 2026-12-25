package com.apishield.service;

import com.apishield.dto.SecurityEventMessage;
import com.apishield.entity.OutboxEvent;
import com.apishield.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OutboxPublishingService {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxPublishingService.class);

    private final OutboxEventRepository outboxRepository;
    private final SecurityEventProducer producer;

    public OutboxPublishingService(
            OutboxEventRepository outboxRepository,
            SecurityEventProducer producer) {
        this.outboxRepository = outboxRepository;
        this.producer = producer;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    @Transactional
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxRepository.findTop100ByPublishedFalseOrderByCreatedAtAsc();

        for (OutboxEvent event : events) {
            try {
                SecurityEventMessage message = new SecurityEventMessage(
                        event.getEventType(),
                        event.getEmail(),
                        event.getIpAddress(),
                        event.getDetails()
                );

                producer.publishEvent(message).get(30, TimeUnit.SECONDS);

                event.setPublished(true);
                event.setPublishedAt(Instant.now());

                outboxRepository.save(event);

                log.info("Outbox event published: id={}", event.getId());

            } catch (Exception e) {
                log.error(
                        "Failed to publish outbox event: id={}",
                        event.getId(),
                        e
                );
            }
        }
    }
}