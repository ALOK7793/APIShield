
package com.apishield.service;

import com.apishield.dto.RegisterRequest;
import com.apishield.repository.SecurityEventRepository;
import com.apishield.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.awaitility.Awaitility.await;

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

        // Register the user.
        authService.register(request);

        // User registration is synchronous.
        assertTrue(
                userRepository.findByEmail(email).isPresent(),
                "Registered user should exist in database"
        );

        // Kafka consumer saves the audit event asynchronously.
        await()
                .atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> {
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
                });
    }
}
