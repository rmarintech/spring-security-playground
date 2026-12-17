package com.rubenmarin.springsecurityplayground.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SecurityController {

    @GetMapping("/public")
    public String getPublicEndpoint(){return "Public endpoint"; }

    @GetMapping("/private")
    public String getPrivateEndpoint(){return "Private endpoint"; }

    @GetMapping("/admin")
    public String getAdminEndpoint(){return "Admin endpoint"; }

    @GetMapping("/profile")
    public String getProfileEndpoint(){return "Profile endpoint"; }
}
