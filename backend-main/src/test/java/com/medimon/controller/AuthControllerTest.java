package com.medimon.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medimon.config.ContainerConfiguration;
import com.medimon.dto.request.SignInRequestDto;
import com.medimon.dto.response.SignInResponseDto;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import com.medimon.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests AuthController functionality for user authentication.
 * Validates sign-in operations, credential validation, and error handling.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
@TestPropertySource(locations = "classpath:application.properties")
class AuthControllerTest {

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

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    private String baseUrl;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
    }

    /**
     * Verifies successful sign-in with valid credentials.
     */
    @Test
    void testSignIn_Success() {
        // Given
        authService.setup();
        SignInRequestDto request = new SignInRequestDto();
        request.setUsername("admin");
        request.setPassword("admin1");

        HttpEntity<SignInRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<SignInResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/auth/signin", entity, SignInResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getToken()).isNotNull();
        assertThat(response.getBody().getToken()).isNotEmpty();
    }

    /**
     * Verifies sign-in fails with invalid credentials.
     */
    @Test
    void testSignIn_InvalidCredentials() {
        // Given
        authService.setup();
        SignInRequestDto request = new SignInRequestDto();
        request.setUsername("admin");
        request.setPassword("wrongpassword");

        HttpEntity<SignInRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<SignInResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/auth/signin", entity, SignInResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    /**
     * Verifies sign-in fails with non-existent user.
     */
    @Test
    void testSignIn_NonExistentUser() {
        // Given
        SignInRequestDto request = new SignInRequestDto();
        request.setUsername("nonexistent");
        request.setPassword("password123");

        HttpEntity<SignInRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<SignInResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/auth/signin", entity, SignInResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    /**
     * Verifies sign-in fails with empty credentials.
     */
    @Test
    void testSignIn_EmptyCredentials() {
        // Given
        SignInRequestDto request = new SignInRequestDto();
        request.setUsername("");
        request.setPassword("");

        HttpEntity<SignInRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<SignInResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/auth/signin", entity, SignInResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    /**
     * Verifies malformed request returns unauthorized status.
     */
    @Test
    void testSignIn_MalformedRequest_Forbidden() {
        // Given
        String malformedRequest = "{\"invalid\": \"json\"}";
        HttpEntity<String> entity = new HttpEntity<>(malformedRequest, headers);

        // When
        ResponseEntity<SignInResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/auth/signin", entity, SignInResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
} 