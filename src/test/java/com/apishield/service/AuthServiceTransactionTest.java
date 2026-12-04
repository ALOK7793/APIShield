
package com.apishield.service;

import com.apishield.dto.RegisterRequest;
import com.apishield.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;

@SpringBootTest
@ActiveProfiles("test")
class AuthServiceTransactionTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private SecurityAuditService securityAuditService;

    @Test
    void registrationShouldRollbackWhenAuditLoggingFails() {

        String email = "rollback-" + UUID.randomUUID() + "@example.com";

        RegisterRequest request = new RegisterRequest();
        request.setUsername("Rollback Test");
        request.setEmail(email);
        request.setPassword("TestPassword123");

        doAnswer(invocation -> {
            userRepository.flush();
            throw new RuntimeException("Simulated audit failure");
        }).when(securityAuditService).logEvent(
                eq("USER_REGISTERED"),
                eq(email),
                isNull(),
                eq("New user registered")
        );

        assertThrows(RuntimeException.class,
                () -> authService.register(request));

        assertFalse(userRepository.existsByEmail(email),
                "User should not exist after transaction rollback");
    }
}
