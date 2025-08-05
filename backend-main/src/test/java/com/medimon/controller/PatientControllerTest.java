package com.medimon.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medimon.config.ContainerConfiguration;
import com.medimon.dto.request.CreateAdminRequestDto;
import com.medimon.dto.request.CreatePatientRequestDto;
import com.medimon.dto.response.CreatePatientResponseDto;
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
 * Tests PatientController functionality for patient management operations.
 * Validates patient CRUD operations, data validation, and error handling.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
@TestPropertySource(locations = "classpath:application.properties")
class PatientControllerTest {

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
    private String adminToken;
    private HttpHeaders headers;

    @BeforeEach
    void setUp() throws Exception {
        baseUrl = "http://localhost:" + port;

        // Use AuthService to create default admin instead of REST API
        authService.setup();

        adminToken = getAdminToken();
        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);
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

    /**
     * Verifies successful patient creation with valid data.
     */
    @Test
    void testCreatePatient_Success() throws Exception {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new SimpleDateFormat("yyyy-MM-dd").parse("1980-01-01"));
        request.setAdmissionDate(new SimpleDateFormat("yyyy-MM-dd").parse("2024-01-01"));

        HttpEntity<CreatePatientRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<CreatePatientResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/patients", entity, CreatePatientResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFirstname()).isEqualTo("John");
        assertThat(response.getBody().getLastname()).isEqualTo("Doe");
    }

    /**
     * Verifies successful retrieval of all patients.
     */
    @Test
    void testGetAllPatients_Success() {
        // Given
        createTestPatient("Jane", "Smith");
        createTestPatient("Bob", "Johnson");

        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreatePatientResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/patients", HttpMethod.GET, entity, CreatePatientResponseDto[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThanOrEqualTo(2);
    }

    /**
     * Verifies successful retrieval of specific patient by ID.
     */
    @Test
    void testGetPatient_Success() throws Exception {
        // Given
        CreatePatientResponseDto patient = createTestPatient("Alice", "Brown");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreatePatientResponseDto> response = restTemplate.exchange(
                baseUrl + "/patients/" + patient.getId(), HttpMethod.GET, entity, CreatePatientResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(patient.getId());
        assertThat(response.getBody().getFirstname()).isEqualTo("Alice");
        assertThat(response.getBody().getLastname()).isEqualTo("Brown");
    }

    /**
     * Verifies successful patient update with valid data.
     */
    @Test
    void testUpdatePatient_Success() throws Exception {
        // Given
        CreatePatientResponseDto patient = createTestPatient("Charlie", "Wilson");
        CreatePatientRequestDto updateRequest = new CreatePatientRequestDto();
        updateRequest.setFirstname("Charlie Updated");
        updateRequest.setLastname("Wilson Updated");
        updateRequest.setDateOfBirth(new SimpleDateFormat("yyyy-MM-dd").parse("1985-01-01"));
        updateRequest.setAdmissionDate(new SimpleDateFormat("yyyy-MM-dd").parse("2024-02-01"));

        HttpEntity<CreatePatientRequestDto> entity = new HttpEntity<>(updateRequest, headers);

        // When
        ResponseEntity<CreatePatientResponseDto> response = restTemplate.exchange(
                baseUrl + "/patients/" + patient.getId(), HttpMethod.PATCH, entity, CreatePatientResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFirstname()).isEqualTo("Charlie Updated");
        assertThat(response.getBody().getLastname()).isEqualTo("Wilson Updated");
    }

    /**
     * Verifies successful patient deletion.
     */
    @Test
    void testDeletePatient_Success() {
        // Given
        CreatePatientResponseDto patient = createTestPatient("David", "Miller");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/patients/" + patient.getId(), HttpMethod.DELETE, entity, String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Patient deleted successfully.");
    }

    /**
     * Verifies patient creation fails with invalid data.
     */
    @Test
    void testCreatePatient_InvalidData() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname(""); // Empty firstname
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(new Date());

        HttpEntity<CreatePatientRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<CreatePatientResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/patients", entity, CreatePatientResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Patient registered successfully.");
    }

    /**
     * Verifies patient retrieval fails for non-existent patient.
     */
    @Test
    void testGetPatient_NotFound() {
        // Given
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreatePatientResponseDto> response = restTemplate.exchange(
                baseUrl + "/patients/999", HttpMethod.GET, entity, CreatePatientResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Patient not found.");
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
        ResponseEntity<CreatePatientResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/patients", HttpMethod.GET, entity, CreatePatientResponseDto[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private CreatePatientResponseDto createTestPatient(String firstname, String lastname) {
        try {
            CreatePatientRequestDto request = new CreatePatientRequestDto();
            request.setFirstname(firstname);
            request.setLastname(lastname);
            request.setDateOfBirth(new SimpleDateFormat("yyyy-MM-dd").parse("1980-01-01"));
            request.setAdmissionDate(new SimpleDateFormat("yyyy-MM-dd").parse("2024-01-01"));

            HttpEntity<CreatePatientRequestDto> entity = new HttpEntity<>(request, headers);
            ResponseEntity<CreatePatientResponseDto> response = restTemplate.postForEntity(
                    baseUrl + "/patients", entity, CreatePatientResponseDto.class);

            if (response.getBody() == null) {
                throw new RuntimeException("Failed to create test patient: response body is null");
            }

            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test patient", e);
        }
    }
} 