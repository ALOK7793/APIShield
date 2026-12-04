
package com.apishield.controller;

import com.apishield.service.BruteForceDetectionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
public class BruteForceController {

    private final BruteForceDetectionService detector;

    public BruteForceController(BruteForceDetectionService detector) {
        this.detector = detector;
    }

    @PostMapping("/api/login/failed")
    public String failedLogin(HttpServletRequest request) {

        String ip = request.getRemoteAddr();

        boolean alert = detector.recordFailedAttempt(ip);

        if (alert) {
            return "SECURITY ALERT: Possible brute-force attack detected!";
        }

        return "Failed login recorded";
    }
}
