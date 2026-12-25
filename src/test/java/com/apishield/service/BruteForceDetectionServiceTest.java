
package com.apishield.service;

import com.apishield.dto.SecurityEventMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BruteForceDetectionServiceTest {

    private SecurityEventProducer securityEventProducer;
    private BruteForceDetectionService bruteForceDetectionService;

    @BeforeEach
    void setUp() {
        securityEventProducer = mock(SecurityEventProducer.class);

        bruteForceDetectionService =
                new BruteForceDetectionService(securityEventProducer);
    }

    @Test
    void shouldAllowFirstFiveFailedAttempts() {

        String ip = "192.168.1.10";

        for (int i = 1; i <= 5; i++) {
            assertFalse(
                    bruteForceDetectionService.recordFailedAttempt(ip)
            );
        }

        assertFalse(bruteForceDetectionService.isBlocked(ip));

        verify(securityEventProducer, never()).publishEvent(any());
    }

    @Test
    void shouldBlockIpAfterSixthFailedAttempt() {

        String ip = "192.168.1.20";

        for (int i = 1; i <= 5; i++) {
            bruteForceDetectionService.recordFailedAttempt(ip);
        }

        assertTrue(
                bruteForceDetectionService.recordFailedAttempt(ip)
        );

        assertTrue(bruteForceDetectionService.isBlocked(ip));

        ArgumentCaptor<SecurityEventMessage> captor =
                ArgumentCaptor.forClass(SecurityEventMessage.class);

        verify(securityEventProducer, times(1))
                .publishEvent(captor.capture());

        assertEquals("IP_BLOCKED", captor.getValue().getEventType());
        assertEquals(ip, captor.getValue().getIpAddress());
    }

    @Test
    void shouldPublishOnlyOneBlockEventForSameIp() {

        String ip = "192.168.1.30";

        for (int i = 1; i <= 7; i++) {
            bruteForceDetectionService.recordFailedAttempt(ip);
        }

        verify(securityEventProducer, times(1)).publishEvent(any());
    }

    @Test
    void shouldResetFailedAttemptsAfterSuccessfulLogin() {

        String ip = "192.168.1.40";

        for (int i = 1; i <= 4; i++) {
            bruteForceDetectionService.recordFailedAttempt(ip);
        }

        bruteForceDetectionService.resetFailedAttempts(ip);

        for (int i = 1; i <= 5; i++) {
            assertFalse(
                    bruteForceDetectionService.recordFailedAttempt(ip)
            );
        }

        assertFalse(bruteForceDetectionService.isBlocked(ip));
    }
}
