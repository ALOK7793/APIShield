
package com.apishield.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class BruteForceDetectionServiceTest {

    @Test
    void ipShouldNotBeBlockedAfterFiveFailedAttempts() {

        SecurityAuditService auditService =
                mock(SecurityAuditService.class);

        BruteForceDetectionService service =
                new BruteForceDetectionService(auditService);

        String ip = "192.168.1.10";

        for (int i = 0; i < 5; i++) {
            service.recordFailedAttempt(ip);
        }

        assertFalse(service.isBlocked(ip));
    }

    @Test
    void ipShouldBeBlockedAfterSixFailedAttempts() {

        SecurityAuditService auditService =
                mock(SecurityAuditService.class);

        BruteForceDetectionService service =
                new BruteForceDetectionService(auditService);

        String ip = "192.168.1.20";

        for (int i = 0; i < 6; i++) {
            service.recordFailedAttempt(ip);
        }

        assertTrue(service.isBlocked(ip));
    }

    @Test
    void blockedIpShouldRemainBlocked() {

        SecurityAuditService auditService =
                mock(SecurityAuditService.class);

        BruteForceDetectionService service =
                new BruteForceDetectionService(auditService);

        String ip = "192.168.1.30";

        for (int i = 0; i < 6; i++) {
            service.recordFailedAttempt(ip);
        }

        assertTrue(service.isBlocked(ip));
        assertTrue(service.isBlocked(ip));
    }
}
