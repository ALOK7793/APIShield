
package com.apishield.service;

import com.apishield.entity.SecurityEvent;
import com.apishield.repository.SecurityEventRepository;
import org.springframework.stereotype.Service;

@Service
public class SecurityAuditService {

    private final SecurityEventRepository securityEventRepository;

    public SecurityAuditService(
            SecurityEventRepository securityEventRepository) {
        this.securityEventRepository = securityEventRepository;
    }

    public void logEvent(
            String eventType,
            String email,
            String ipAddress,
            String details) {

        SecurityEvent event = new SecurityEvent(
                eventType,
                email,
                ipAddress,
                details
        );

        securityEventRepository.save(event);
    }
}
