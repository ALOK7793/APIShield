
package com.apishield.controller;

import com.apishield.service.RequestTrackerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class RequestController {

    private final RequestTrackerService requestTrackerService;

    public RequestController(RequestTrackerService requestTrackerService) {
        this.requestTrackerService = requestTrackerService;
    }

    @GetMapping("/api/check")
    public ResponseEntity<String> checkRequest(HttpServletRequest request) {

        String ip = request.getRemoteAddr();

        boolean allowed = requestTrackerService.isAllowed(ip);

        if (allowed) {
            return ResponseEntity.ok("REQUEST ALLOWED");
        } else {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("REQUEST BLOCKED: Rate limit exceeded");
        }
    }
    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "application", "APIShield",
                "status", "running",
                "documentation", "/swagger-ui/index.html"
        );
    }
}
