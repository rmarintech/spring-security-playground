package com.rubenmarin.springsecurityplayground.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @PreAuthorize("hasRole('ADMIN')")
    public String getAdminInformation() {
        return "Confidential admin information";
    }
}
