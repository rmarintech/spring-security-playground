package com.rubenmarin.springsecurityplayground.controller;

import com.rubenmarin.springsecurityplayground.service.AdminService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SecurityController {

    private final AdminService adminService;

    public SecurityController(AdminService adminService) {
        this.adminService = adminService;
    }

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
        return adminService.getAdminInformation();
    }

    @GetMapping("/profile")
    public ProfileDTO getProfileEndpoint() {

        SecurityContext securityContext = SecurityContextHolder.getContext();

        Authentication authentication = securityContext.getAuthentication();


        String username = authentication.getName();
        List<String> authorities = authentication.getAuthorities().stream().map(auth -> auth.getAuthority()).toList();
        boolean authenticated = authentication.isAuthenticated();

        String adminInfo ="";

        if (authentication.getAuthorities().stream().anyMatch(auth ->auth.getAuthority().equals("ROLE_ADMIN"))) {
            adminInfo = adminService.getAdminInformation();
        }

        return new ProfileDTO(username, authorities, authenticated, adminInfo);
    }

    @GetMapping("/profile2")
    public String getProfile2Endpoint(Authentication authentication) {
        return authentication.getName();
    }


    @GetMapping("/userinfo/{username}")
    public String getUserInfo(@PathVariable String username) {
        return adminService.getUserInformation(username);
    }

    @GetMapping("/internal")
    public String internalEndpoint() {
        return "Internal service information";
    }
}
