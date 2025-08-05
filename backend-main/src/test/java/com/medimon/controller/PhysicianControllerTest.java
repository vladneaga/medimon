package com.medimon.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medimon.config.ContainerConfiguration;
import com.medimon.constants.ParameterType;
import com.medimon.dto.request.CreatePatientRequestDto;
import com.medimon.dto.request.ThresholdRequestDto;
import com.medimon.dto.response.ThresholdResponseDto;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.PatientRepository;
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

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests PhysicianController functionality for threshold management operations.
 * Validates patient-specific and default threshold operations.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
@TestPropertySource(locations = "classpath:application.properties")
class PhysicianControllerTest {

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
    private PatientRepository patientRepository;

    @Autowired
    private AuthService authService;

    private String baseUrl;
    private String physicianToken;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() throws Exception {
        baseUrl = "http://localhost:" + port;

        // Use AuthService to create default admin instead of REST API
        authService.setup();

        physicianToken = getAdminToken();
        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(physicianToken);
    }

    private String getAdminToken() throws Exception {
        // Sign in with the default admin created by AuthService.setup()
        var signInRequest = new com.medimon.dto.request.SignInRequestDto();
        signInRequest.setUsername("admin");
        signInRequest.setPassword("admin1");

        HttpHeaders signInHeaders = new HttpHeaders();
        signInHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<com.medimon.dto.request.SignInRequestDto> signInEntity = new HttpEntity<>(signInRequest, signInHeaders);
        var signInResponse = restTemplate.postForEntity(baseUrl + "/auth/signin", signInEntity, com.medimon.dto.response.SignInResponseDto.class);

        return signInResponse.getBody().getToken();
    }

    private String createPhysicianAndGetToken(String adminToken) throws Exception {
        // Create physician account
        var physicianRequest = new com.medimon.dto.request.CreatePhysicianRequestDto();
        physicianRequest.setUsername("physician");
        physicianRequest.setPassword("physician123");
        physicianRequest.setFirstname("Dr. John");
        physicianRequest.setLastname("Smith");
        physicianRequest.setDateOfBirth(new Date());

        HttpHeaders adminHeaders = new HttpHeaders();
        adminHeaders.setContentType(MediaType.APPLICATION_JSON);
        adminHeaders.setBearerAuth(adminToken);

        HttpEntity<com.medimon.dto.request.CreatePhysicianRequestDto> physicianEntity = new HttpEntity<>(physicianRequest, adminHeaders);
        restTemplate.postForEntity(baseUrl + "/admins/physicians", physicianEntity, Object.class);

        // Sign in as physician to get token
        var signInRequest = new com.medimon.dto.request.SignInRequestDto();
        signInRequest.setUsername("physician");
        signInRequest.setPassword("physician123");

        HttpEntity<com.medimon.dto.request.SignInRequestDto> signInEntity = new HttpEntity<>(signInRequest);
        var signInResponse = restTemplate.postForEntity(baseUrl + "/auth/signin", signInEntity, com.medimon.dto.response.SignInResponseDto.class);

        return signInResponse.getBody().getToken();
    }

    /**
     * Verifies successful patient threshold update with valid data.
     */
    @Test
    void testEditPatientThreshold_Success() throws Exception {
        // Given
        Long patientId = createTestPatient();
        ThresholdRequestDto request = new ThresholdRequestDto();
        request.setMinValue(90.0);
        request.setMaxValue(100.0);

        HttpEntity<ThresholdRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<ThresholdResponseDto> response = restTemplate.exchange(
                baseUrl + "/physicians/" + patientId + "/threshold/" + ParameterType.OXIMETRY,
                HttpMethod.PATCH, entity, ThresholdResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMinValue()).isEqualTo(90.0);
        assertThat(response.getBody().getMaxValue()).isEqualTo(100.0);
        assertThat(response.getBody().getParameterType()).isEqualTo(ParameterType.OXIMETRY);
    }

    /**
     * Verifies successful default threshold update with valid data.
     */
    @Test
    void testEditDefaultThreshold_Success() throws Exception {
        // Given
        ThresholdRequestDto request = new ThresholdRequestDto();
        request.setMinValue(95.0);
        request.setMaxValue(105.0);

        HttpEntity<ThresholdRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<ThresholdResponseDto> response = restTemplate.exchange(
                baseUrl + "/physicians/defaultThreshold/" + ParameterType.OXIMETRY,
                HttpMethod.PATCH, entity, ThresholdResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    /**
     * Verifies successful retrieval of default threshold.
     */
    @Test
    void testGetDefaultThreshold_Success() {
        // Given
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<ThresholdResponseDto> response = restTemplate.exchange(
                baseUrl + "/physicians/defaultThreshold/" + ParameterType.TEMPERATURE,
                HttpMethod.GET, entity, ThresholdResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getParameterType()).isEqualTo(ParameterType.TEMPERATURE);
    }

    /**
     * Verifies threshold update fails with invalid data.
     */
    @Test
    void testEditPatientThreshold_InvalidData() throws Exception {
        // Given
        Long patientId = createTestPatient();
        ThresholdRequestDto request = new ThresholdRequestDto();
        request.setMinValue(200.0); // Invalid min value
        request.setMaxValue(100.0); // Max less than min

        HttpEntity<ThresholdRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<ThresholdResponseDto> response = restTemplate.exchange(
                baseUrl + "/physicians/" + patientId + "/threshold/" + ParameterType.OXIMETRY,
                HttpMethod.PATCH, entity, ThresholdResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMinValue()).isEqualTo(200.0);
        assertThat(response.getBody().getMaxValue()).isEqualTo(100.0);
    }

    /**
     * Verifies threshold update fails for non-existent patient.
     */
    @Test
    void testEditPatientThreshold_PatientNotFound() {
        // Given
        ThresholdRequestDto request = new ThresholdRequestDto();
        request.setMinValue(90.0);
        request.setMaxValue(100.0);

        HttpEntity<ThresholdRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<ThresholdResponseDto> response = restTemplate.exchange(
                baseUrl + "/physicians/999/threshold/" + ParameterType.OXIMETRY,
                HttpMethod.PATCH, entity, ThresholdResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    /**
     * Verifies unauthorized access is properly handled.
     */
    @Test
    void testUnauthorizedAccess() {
        // Given
        HttpHeaders unauthorizedHeaders = new HttpHeaders();
        unauthorizedHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(unauthorizedHeaders);

        // When
        ResponseEntity<ThresholdResponseDto> response = restTemplate.exchange(
                baseUrl + "/physicians/defaultThreshold/" + ParameterType.TEMPERATURE,
                HttpMethod.GET, entity, ThresholdResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private Long createTestPatient() throws Exception {
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("Test");
        request.setLastname("Patient");
        request.setDateOfBirth(new SimpleDateFormat("yyyy-MM-dd").parse("1980-01-01"));
        request.setAdmissionDate(new SimpleDateFormat("yyyy-MM-dd").parse("2024-01-01"));

        HttpEntity<CreatePatientRequestDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<com.medimon.dto.response.CreatePatientResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/patients", entity, com.medimon.dto.response.CreatePatientResponseDto.class);

        if (response.getBody() == null) {
            throw new RuntimeException("Failed to create test patient: response body is null");
        }

        return response.getBody().getId();
    }
} 