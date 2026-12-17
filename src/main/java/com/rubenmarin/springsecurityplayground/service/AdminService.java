package com.rubenmarin.springsecurityplayground.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @PreAuthorize("hasRole('ADMIN')")
    public String getAdminInformation() {
        return "Confidential admin information";
    }

    /**
     *
     * Permite que un usuario consulte únicamente su propia información,
     * mientras que un administrador podrá consultar la de cualquier usuario
     */

    @PreAuthorize("hasRole('ADMIN') or #username == authentication.name")
    public String getUserInformation(String username) {
        return "Information about " + username;
    }
}
