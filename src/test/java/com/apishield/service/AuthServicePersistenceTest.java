
package com.apishield.service;

import com.apishield.dto.RegisterRequest;
import com.apishield.entity.SecurityEvent;
import com.apishield.repository.SecurityEventRepository;
import com.apishield.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class AuthServicePersistenceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SecurityEventRepository securityEventRepository;

    @Test
    void registrationShouldPersistUserAndAuditEvent() {

        String email = "success-" + UUID.randomUUID() + "@example.com";

        RegisterRequest request = new RegisterRequest();
        request.setUsername("Persistence Test");
        request.setEmail(email);
        request.setPassword("TestPassword123");

        // Perform actual registration using the real audit service.
        authService.register(request);

        // Verify user was saved.
        assertTrue(
                userRepository.findByEmail(email).isPresent(),
                "Registered user should exist in database"
        );

        // Verify registration audit event was saved.
        boolean auditEventExists = securityEventRepository.findAll()
                .stream()
                .anyMatch(event ->
                        "USER_REGISTERED".equals(event.getEventType())
                                && email.equals(event.getEmail())
                );

        assertTrue(
                auditEventExists,
                "USER_REGISTERED audit event should exist in database"
        );
    }
}
