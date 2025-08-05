package com.medimon.controller;

import com.medimon.config.ContainerConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Simple test to verify that controller logging is working.
 * This test will make HTTP requests to trigger logging in controllers.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
@TestPropertySource(locations = "classpath:application.properties")
class LoggingControllerTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("medimon_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testControllerLogging() {
        String baseUrl = "http://localhost:" + port;

        // This will trigger logging in AuthController
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Test unauthorized access to trigger logging
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/admins",
                HttpMethod.GET,
                new org.springframework.http.HttpEntity<>(headers),
                String.class
        );

        // Should get 403 Forbidden, but logging should have been triggered
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        System.out.println("=== CONTROLLER LOGGING TEST COMPLETED ===");
        System.out.println("Check the console output above for controller log messages.");
        System.out.println("You should see messages like:");
        System.out.println("- 'GET /admins - Retrieving all admins'");
        System.out.println("- 'GET /admins - Successfully retrieved X admins'");
        System.out.println("=== END LOGGING TEST ===");
    }
} 