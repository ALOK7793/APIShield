
package com.apishield.service;

import com.apishield.dto.LoginRequest;
import com.apishield.dto.RegisterRequest;
import com.apishield.dto.SecurityEventMessage;
import com.apishield.entity.OutboxEvent;
import com.apishield.entity.User;
import com.apishield.repository.OutboxEventRepository;
import com.apishield.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final BruteForceDetectionService bruteForceDetectionService;
    private final SecurityEventProducer securityEventProducer;

    public AuthService(
            UserRepository userRepository,
            OutboxEventRepository outboxEventRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            BruteForceDetectionService bruteForceDetectionService,
            SecurityEventProducer securityEventProducer) {

        this.userRepository = userRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.bruteForceDetectionService = bruteForceDetectionService;
        this.securityEventProducer = securityEventProducer;
    }

    @Transactional
    public void register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRole("USER");

        userRepository.save(user);

        OutboxEvent event = new OutboxEvent(
                "USER_REGISTERED",
                email,
                null,
                "New user registered"
        );

        outboxEventRepository.save(event);
    }

    public String login(LoginRequest request, String ip) {

        String email = request.getEmail().trim().toLowerCase();

        if (bruteForceDetectionService.isBlocked(ip)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many failed login attempts. Try again later."
            );
        }

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            bruteForceDetectionService.recordFailedAttempt(ip);

            publishLoginEvent("LOGIN_FAILED", email, ip,
                    "Invalid email or password");

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            bruteForceDetectionService.recordFailedAttempt(ip);

            publishLoginEvent("LOGIN_FAILED", email, ip,
                    "Invalid email or password");

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        bruteForceDetectionService.resetFailedAttempts(ip);

        publishLoginEvent("LOGIN_SUCCESS", email, ip,
                "User logged in successfully");

        return jwtService.generateToken(user.getEmail());
    }

    private void publishLoginEvent(
            String eventType,
            String email,
            String ip,
            String details) {

        securityEventProducer.publishEvent(
                new SecurityEventMessage(eventType, email, ip, details)
        );
    }
}
