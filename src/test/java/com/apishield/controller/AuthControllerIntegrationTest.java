
package com.apishield.controller;

import com.apishield.service.JwtService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Test
    void registrationAndLoginShouldReturnValidJwt() throws Exception {

        String email = "auth-" + UUID.randomUUID() + "@example.com";
        String password = "TestPassword123";

        registerUser(email, password);

        String token = loginUser(email, password);

        assertFalse(token.isBlank());
    }

    @Test
    void protectedEndpointShouldRequireValidJwt() throws Exception {

        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());

        String email = "protected-" + UUID.randomUUID() + "@example.com";
        String password = "TestPassword123";

        registerUser(email, password);

        String token = loginUser(email, password);

        mockMvc.perform(get("/api/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void malformedTokenShouldBeRejected() throws Exception {

        mockMvc.perform(get("/api/me")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tamperedTokenShouldBeRejected() throws Exception {

        JwtService testJwtService = new JwtService(jwtSecret, 3600000);

        String validToken = testJwtService.generateToken("fake@example.com");

        String[] parts = validToken.split("\\.");

        parts[1] = (parts[1].startsWith("A") ? "B" : "A")
                + parts[1].substring(1);

        String tamperedToken = String.join(".", parts);

        mockMvc.perform(get("/api/me")
                        .header("Authorization", "Bearer " + tamperedToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokenShouldBeRejected() throws Exception {

        JwtService expiredJwtService = new JwtService(jwtSecret, -1000);

        String expiredToken =
                expiredJwtService.generateToken("fake@example.com");

        mockMvc.perform(get("/api/me")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUserShouldNotAccessAdminEndpoint() throws Exception {

        String email = "user-" + UUID.randomUUID() + "@example.com";
        String password = "TestPassword123";

        registerUser(email, password);

        String token = loginUser(email, password);

        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminShouldAccessAdminEndpoint() throws Exception {

        String email = "admin-" + UUID.randomUUID() + "@example.com";
        String password = "TestPassword123";

        registerUser(email, password);

        int updatedRows = jdbcTemplate.update(
                "UPDATE app_users SET role = ? WHERE email = ?",
                "ADMIN",
                email
        );

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Could not promote test user to ADMIN"
            );
        }

        String token = loginUser(email, password);

        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotAccessAnotherUsersOrder() throws Exception {

        String userAEmail = "owner-" + UUID.randomUUID() + "@example.com";
        String userBEmail = "attacker-" + UUID.randomUUID() + "@example.com";
        String password = "TestPassword123";

        registerUser(userAEmail, password);
        registerUser(userBEmail, password);

        String userAToken = loginUser(userAEmail, password);
        String userBToken = loginUser(userBEmail, password);

        long orderId = createOrder(userAToken, "Private Product");

        // User B attempts to access User A's order.
        mockMvc.perform(get("/api/orders/" + orderId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCanAccessOwnOrder() throws Exception {

        String email = "orderowner-" + UUID.randomUUID() + "@example.com";
        String password = "TestPassword123";

        registerUser(email, password);

        String token = loginUser(email, password);

        long orderId = createOrder(token, "My Product");

        mockMvc.perform(get("/api/orders/" + orderId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
    @Test
    void rateLimitShouldBlockSixthRequest() throws Exception {
        String testIp = "192.0.2." +
                (1 + Math.floorMod(UUID.randomUUID().hashCode(), 254));

        for (int i = 1; i <= 5; i++) {
            mockMvc.perform(get("/api/check")
                            .with(request -> {
                                request.setRemoteAddr(testIp);
                                return request;
                            }))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/api/check")
                        .with(request -> {
                            request.setRemoteAddr(testIp);
                            return request;
                        }))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void repeatedFailedLoginsShouldBlockIp() throws Exception {
        String testIp = "198.51.100." +
                (1 + Math.floorMod(UUID.randomUUID().hashCode(), 254));

        String email = "bruteforce-" +
                UUID.randomUUID() + "@example.com";

        Map<String, String> login = Map.of(
                "email", email,
                "password", "WrongPassword123"
        );

        for (int i = 1; i <= 6; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .with(request -> {
                                request.setRemoteAddr(testIp);
                                return request;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(login)))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/auth/login")
                        .with(request -> {
                            request.setRemoteAddr(testIp);
                            return request;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isTooManyRequests());
    }

    private void registerUser(String email, String password)
            throws Exception {

        Map<String, String> registration = Map.of(
                "username", "Security Test",
                "email", email,
                "password", password
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registration)))
                .andExpect(status().isCreated());
    }

    private String loginUser(String email, String password)
            throws Exception {

        Map<String, String> login = Map.of(
                "email", email,
                "password", password
        );

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode response = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        return response.get("token").asText();
    }

    private long createOrder(String token, String productName)
            throws Exception {

        Map<String, String> request = Map.of(
                "productName", productName
        );

        MvcResult result = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = objectMapper.readTree(
                result.getResponse().getContentAsString()
        );

        return response.get("id").asLong();
    }
}
