
package com.apishield.service;

import com.apishield.dto.SecurityEventMessage;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BruteForceDetectionService {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    private static final Duration TIME_WINDOW =
            Duration.ofMinutes(15);

    private static final Duration BLOCK_DURATION =
            Duration.ofMinutes(15);

    private final SecurityEventProducer securityEventProducer;

    private final ConcurrentHashMap<String, List<Instant>> failedAttempts =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, Instant> blockedIps =
            new ConcurrentHashMap<>();

    public BruteForceDetectionService(
            SecurityEventProducer securityEventProducer) {

        this.securityEventProducer = securityEventProducer;
    }

    public boolean recordFailedAttempt(String ip) {

        Instant now = Instant.now();

        int currentAttempts = failedAttempts.compute(ip, (key, previous) -> {

            List<Instant> attempts = previous == null
                    ? new ArrayList<>()
                    : new ArrayList<>(previous);

            attempts.removeIf(time ->
                    time.isBefore(now.minus(TIME_WINDOW))
            );

            attempts.add(now);

            return attempts;
        }).size();

        System.out.println("Failed login from: " + ip);
        System.out.println("Failed attempts in 15 minutes: " + currentAttempts);

        if (currentAttempts >= MAX_FAILED_ATTEMPTS + 1) {

            boolean newlyBlocked = blockedIps.putIfAbsent(
                    ip,
                    now.plus(BLOCK_DURATION)
            ) == null;

            if (newlyBlocked) {

                generateAlert(ip, currentAttempts);

                SecurityEventMessage event = new SecurityEventMessage(
                        "IP_BLOCKED",
                        null,
                        ip,
                        "IP blocked after repeated failed login attempts"
                );

                securityEventProducer.publishEvent(event);
            }

            return true;
        }

        return false;
    }

    public boolean isBlocked(String ip) {

        Instant expiry = blockedIps.get(ip);

        if (expiry == null) {
            return false;
        }

        if (Instant.now().isAfter(expiry)) {
            blockedIps.remove(ip, expiry);
            failedAttempts.remove(ip);
            return false;
        }

        return true;
    }

    public void resetFailedAttempts(String ip) {
        failedAttempts.remove(ip);
    }

    private void generateAlert(String ip, int attempts) {

        System.out.println("========== SECURITY ALERT ==========");
        System.out.println("Suspicious IP: " + ip);
        System.out.println("Failed attempts: " + attempts);
        System.out.println("IP blocked for 15 minutes");
        System.out.println("====================================");
    }
}
