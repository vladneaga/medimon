package com.medimon.config;

import com.medimon.service.AuthService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Sets up the initial data for the application.
 */
@Component
public class DataInitializer {

    private final AuthService authService;

    /**
     * Constructs a new DataInitializer.
     *
     * @param authService service responsible for authentication and user setup
     */
    @Autowired
    public DataInitializer(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Initializes a default admin account
     */
    @PostConstruct
    public void initAdmin() {
        authService.setup();
    }
}
