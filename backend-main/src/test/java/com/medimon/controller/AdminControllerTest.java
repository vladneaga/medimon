package com.medimon.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medimon.config.ContainerConfiguration;
import com.medimon.constants.DeviceStatus;
import com.medimon.dto.request.CreateAdminRequestDto;
import com.medimon.dto.request.CreateDeviceRequestDto;
import com.medimon.dto.request.CreatePhysicianRequestDto;
import com.medimon.dto.response.CreateAdminResponseDto;
import com.medimon.dto.response.CreateDeviceResponseDto;
import com.medimon.dto.response.CreatePhysicianResponseDto;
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

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests AdminController functionality for admin, physician, and device management.
 * Validates CRUD operations, authorization, and error handling.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
@TestPropertySource(locations = "classpath:application.properties")
class AdminControllerTest {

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
     * Verifies successful admin creation with valid data.
     */
    @Test
    void testCreateAdmin_Success() throws Exception {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("newadmin");
        request.setPassword("password123");
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());

        HttpEntity<CreateAdminRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<CreateAdminResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins", entity, CreateAdminResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getUsername()).isEqualTo("newadmin");
        assertThat(response.getBody().getRole()).isEqualTo("ROLE_ADMIN");
    }

    /**
     * Verifies successful retrieval of all admins.
     */
    @Test
    void testGetAdmins_Success() {
        // Given
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreateAdminResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/admins", HttpMethod.GET, entity, CreateAdminResponseDto[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThan(0);
    }

    /**
     * Verifies successful physician creation with valid data.
     */
    @Test
    void testCreatePhysician_Success() throws Exception {
        // Given
        CreatePhysicianRequestDto request = new CreatePhysicianRequestDto();
        request.setUsername("physician1");
        request.setPassword("password123");
        request.setFirstname("Dr. Jane");
        request.setLastname("Smith");
        request.setDateOfBirth(new Date());

        HttpEntity<CreatePhysicianRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<CreatePhysicianResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins/physicians", entity, CreatePhysicianResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFirstname()).isEqualTo("Dr. Jane");
        assertThat(response.getBody().getLastname()).isEqualTo("Smith");
    }

    /**
     * Verifies successful retrieval of all physicians.
     */
    @Test
    void testGetAllPhysicians_Success() {
        // Given
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreatePhysicianResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/admins/physicians", HttpMethod.GET, entity, CreatePhysicianResponseDto[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    /**
     * Verifies successful retrieval of specific physician by ID.
     */
    @Test
    void testGetPhysician_Success() {
        // Given
        CreatePhysicianResponseDto physician = createTestPhysician("physician2", "Dr. Bob", "Johnson");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreatePhysicianResponseDto> response = restTemplate.exchange(
                baseUrl + "/admins/physicians/" + physician.getId(), HttpMethod.GET, entity, CreatePhysicianResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFirstname()).isEqualTo("Dr. Bob");
        assertThat(response.getBody().getLastname()).isEqualTo("Johnson");
    }

    /**
     * Verifies successful physician update with valid data.
     */
    @Test
    void testEditPhysician_Success() throws Exception {
        // Given
        CreatePhysicianResponseDto physician = createTestPhysician("physician3", "Dr. Alice", "Brown");
        CreatePhysicianRequestDto updateRequest = new CreatePhysicianRequestDto();
        updateRequest.setUsername("physician3_updated");
        updateRequest.setPassword("newpassword");
        updateRequest.setFirstname("Dr. Alice Updated");
        updateRequest.setLastname("Brown Updated");
        updateRequest.setDateOfBirth(new Date());

        HttpEntity<CreatePhysicianRequestDto> entity = new HttpEntity<>(updateRequest, headers);

        // When
        ResponseEntity<CreatePhysicianResponseDto> response = restTemplate.exchange(
                baseUrl + "/admins/physicians/" + physician.getId(), HttpMethod.PATCH, entity, CreatePhysicianResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFirstname()).isEqualTo("Dr. Alice Updated");
        assertThat(response.getBody().getLastname()).isEqualTo("Brown Updated");
    }

    /**
     * Verifies successful physician deletion.
     */
    @Test
    void testDeletePhysician_Success() {
        // Given
        CreatePhysicianResponseDto physician = createTestPhysician("physician4", "Dr. Charlie", "Wilson");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/admins/physicians/" + physician.getId(), HttpMethod.DELETE, entity, String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    /**
     * Verifies successful device creation with valid data.
     */
    @Test
    void testCreateDevice_Success() {
        // Given
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername("device1");
        request.setStatus("active");

        HttpEntity<CreateDeviceRequestDto> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<CreateDeviceResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins/devices", entity, CreateDeviceResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(DeviceStatus.ACTIVE);
    }

    /**
     * Verifies successful device update with valid data.
     */
    @Test
    void testEditDevice_Success() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device2", "active");
        CreateDeviceRequestDto updateRequest = new CreateDeviceRequestDto();
        updateRequest.setUsername("device2_updated");
        updateRequest.setStatus("inactive");

        HttpEntity<CreateDeviceRequestDto> entity = new HttpEntity<>(updateRequest, headers);

        // When
        ResponseEntity<CreateDeviceResponseDto> response = restTemplate.exchange(
                baseUrl + "/admins/devices/" + device.getId(), HttpMethod.PATCH, entity, CreateDeviceResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(DeviceStatus.INACTIVE);
    }

    /**
     * Verifies admin creation fails with duplicate username.
     */
    @Test
    void testCreateAdmin_DuplicateUsername() throws Exception {
        // Given
        CreateAdminRequestDto request1 = new CreateAdminRequestDto();
        request1.setUsername("duplicateadmin");
        request1.setPassword("password123");
        request1.setFirstname("John");
        request1.setLastname("Doe");
        request1.setDateOfBirth(new Date());

        CreateAdminRequestDto request2 = new CreateAdminRequestDto();
        request2.setUsername("duplicateadmin");
        request2.setPassword("password456");
        request2.setFirstname("Jane");
        request2.setLastname("Smith");
        request2.setDateOfBirth(new Date());

        HttpEntity<CreateAdminRequestDto> entity1 = new HttpEntity<>(request1, headers);
        HttpEntity<CreateAdminRequestDto> entity2 = new HttpEntity<>(request2, headers);

        // When
        restTemplate.postForEntity(baseUrl + "/admins", entity1, CreateAdminResponseDto.class);
        ResponseEntity<CreateAdminResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins", entity2, CreateAdminResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Could not register admin!");
    }

    /**
     * Verifies physician creation fails with duplicate username.
     */
    @Test
    void testCreatePhysician_DuplicateUsername() throws Exception {
        // Given
        CreatePhysicianRequestDto request1 = new CreatePhysicianRequestDto();
        request1.setUsername("duplicatephysician");
        request1.setPassword("password123");
        request1.setFirstname("Dr. John");
        request1.setLastname("Doe");
        request1.setDateOfBirth(new Date());

        CreatePhysicianRequestDto request2 = new CreatePhysicianRequestDto();
        request2.setUsername("duplicatephysician");
        request2.setPassword("password456");
        request2.setFirstname("Dr. Jane");
        request2.setLastname("Smith");
        request2.setDateOfBirth(new Date());

        HttpEntity<CreatePhysicianRequestDto> entity1 = new HttpEntity<>(request1, headers);
        HttpEntity<CreatePhysicianRequestDto> entity2 = new HttpEntity<>(request2, headers);

        // When
        restTemplate.postForEntity(baseUrl + "/admins/physicians", entity1, CreatePhysicianResponseDto.class);
        ResponseEntity<CreatePhysicianResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins/physicians", entity2, CreatePhysicianResponseDto.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getMessage()).isEqualTo("Could not register physician!");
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
        ResponseEntity<CreateAdminResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/admins", HttpMethod.GET, entity, CreateAdminResponseDto[].class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private CreateAdminResponseDto createTestAdmin(String username, String firstname, String lastname) {
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername(username);
        request.setPassword("password123");
        request.setFirstname(firstname);
        request.setLastname(lastname);
        request.setDateOfBirth(new Date());

        HttpEntity<CreateAdminRequestDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<CreateAdminResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins", entity, CreateAdminResponseDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        return response.getBody();
    }

    private CreatePhysicianResponseDto createTestPhysician(String username, String firstname, String lastname) {
        CreatePhysicianRequestDto request = new CreatePhysicianRequestDto();
        request.setUsername(username);
        request.setPassword("password123");
        request.setFirstname(firstname);
        request.setLastname(lastname);
        request.setDateOfBirth(new Date());

        HttpEntity<CreatePhysicianRequestDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<CreatePhysicianResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins/physicians", entity, CreatePhysicianResponseDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        return response.getBody();
    }

    private CreateDeviceResponseDto createTestDevice(String username, String status) {
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername(username);
        request.setStatus(status);

        HttpEntity<CreateDeviceRequestDto> entity = new HttpEntity<>(request, headers);
        ResponseEntity<CreateDeviceResponseDto> response = restTemplate.postForEntity(
                baseUrl + "/admins/devices", entity, CreateDeviceResponseDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        return response.getBody();
    }
} 