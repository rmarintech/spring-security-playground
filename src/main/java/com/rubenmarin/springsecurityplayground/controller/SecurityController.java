package com.rubenmarin.springsecurityplayground.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SecurityController {

    @GetMapping("/public")
    public String getPublicEndpoint() {
        return "Public endpoint";
    }

    @GetMapping("/private")
    public String getPrivateEndpoint() {
        return "Private endpoint";
    }

    @GetMapping("/admin")
    public String getAdminEndpoint() {
        return "Admin endpoint";
    }

    @GetMapping("/profile")
    public ProfileDTO getProfileEndpoint() {

        SecurityContext securityContext = SecurityContextHolder.getContext();

        Authentication authentication = securityContext.getAuthentication();


        String username = authentication.getName();
        List<String> authorities = authentication.getAuthorities().stream().map(auth -> auth.getAuthority()).toList();
        boolean authenticated = authentication.isAuthenticated();

        return new ProfileDTO(username, authorities, authenticated);
    }

    @GetMapping("/profile2")
    public String getProfile2Endpoint(Authentication authentication) {
        return authentication.getName();
    }
}
