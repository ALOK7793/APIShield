
package com.apishield.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProfileController {

    @GetMapping("/api/me")
    public String getMyProfile(Authentication authentication) {

        return "Authenticated successfully. Your email: "
                + authentication.getName();
    }
}
