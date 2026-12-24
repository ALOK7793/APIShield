
package com.apishield.service;

import com.apishield.dto.RegisterRequest;
import com.apishield.entity.OutboxEvent;
import com.apishield.repository.OutboxEventRepository;
import com.apishield.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class AuthServiceTransactionTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void registrationShouldPersistUserAndOutboxEvent() {

        String email = "outbox-" + System.nanoTime() + "@example.com";

        RegisterRequest request = new RegisterRequest();
        request.setUsername("Outbox Test");
        request.setEmail(email);
        request.setPassword("TestPassword123!");

        authService.register(request);

        assertTrue(userRepository.findByEmail(email).isPresent());

        OutboxEvent event = outboxEventRepository
                .findTop100ByPublishedFalseOrderByCreatedAtAsc()
                .stream()
                .filter(e -> email.equals(e.getEmail()))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("Outbox event was not saved"));

        assertEquals("USER_REGISTERED", event.getEventType());
        assertEquals(email, event.getEmail());
        assertTrue(!event.isPublished());
    }
}
