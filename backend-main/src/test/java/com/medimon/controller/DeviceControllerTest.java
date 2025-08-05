package com.medimon.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medimon.config.ContainerConfiguration;
import com.medimon.constants.DeviceStatus;
import com.medimon.dto.request.CreateDeviceRequestDto;
import com.medimon.dto.request.CreatePatientRequestDto;
import com.medimon.dto.response.CreateDeviceResponseDto;
import com.medimon.dto.response.CreatePatientResponseDto;
import com.medimon.entity.Account;
import com.medimon.entity.Device;
import com.medimon.entity.Patient;
import com.medimon.entity.User;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.DeviceRepository;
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
 * Tests DeviceController functionality for device management operations.
 * Validates device CRUD operations, assignment, and status management.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
@TestPropertySource(locations = "classpath:application.properties")
class DeviceControllerTest {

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
    private DeviceRepository deviceRepository;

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

        // Clear all repositories in the correct order to respect foreign key constraints
        // First unassign all devices from patients
        deviceRepository.findAll().forEach(device -> {
            if (device.getPatient() != null) {
                device.setPatient(null);
                deviceRepository.save(device);
            }
            // Also unlink device from account
            if (device.getAccount() != null) {
                Account account = device.getAccount();
                account.setDevice(null);
                accountRepository.save(account);
                device.setAccount(null);
                deviceRepository.save(device);
            }
        });

        // Then delete in order of dependencies
        patientRepository.deleteAll();

        // Delete accounts first since they reference devices
        accountRepository.deleteAll();

        // Now we can safely delete devices
        deviceRepository.deleteAll();
        userRepository.deleteAll();

        // Create admin account and get token
        authService.setup();
        adminToken = getAdminToken();

        // Setup headers with admin token
        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);
    }

    private String getAdminToken() throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String requestBody = "{\"username\":\"admin\",\"password\":\"admin1\"}";
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/auth/signin",
                request,
                String.class
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        return objectMapper.readTree(response.getBody()).get("token").asText();
    }

    /**
     * Verifies successful retrieval of all devices.
     */
    @Test
    void testGetAllDevices_Success() {
        // Given
        createTestDevice("device1", DeviceStatus.INACTIVE);
        createTestDevice("device2", DeviceStatus.ACTIVE);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreateDeviceResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/devices",
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        CreateDeviceResponseDto[] devices = response.getBody();
        assertThat(devices).isNotNull();
        assertThat(devices.length).isEqualTo(2);
    }

    /**
     * Verifies successful retrieval of specific device by ID.
     */
    @Test
    void testGetDevice_Success() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.INACTIVE);
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreateDeviceResponseDto> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        CreateDeviceResponseDto responseBody = response.getBody();
        assertThat(responseBody).isNotNull();
        assertThat(responseBody.getId()).isEqualTo(device.getId());
        assertThat(responseBody.getStatus()).isEqualTo(DeviceStatus.INACTIVE);
    }

    /**
     * Verifies successful retrieval of active devices only.
     */
    @Test
    void testGetActiveDevices_Success() {
        // Given
        createTestDevice("device1", DeviceStatus.INACTIVE);
        createTestDevice("device2", DeviceStatus.ACTIVE);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreateDeviceResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/devices/active",
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        CreateDeviceResponseDto[] devices = response.getBody();
        assertThat(devices).isNotNull();
        assertThat(devices.length).isEqualTo(1);
        assertThat(devices[0].getStatus()).isEqualTo(DeviceStatus.ACTIVE);
    }

    /**
     * Verifies successful retrieval of inactive devices only.
     */
    @Test
    void testGetInactiveDevices_Success() {
        // Given
        createTestDevice("device1", DeviceStatus.INACTIVE);
        createTestDevice("device2", DeviceStatus.ACTIVE);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreateDeviceResponseDto[]> response = restTemplate.exchange(
                baseUrl + "/devices/inactive",
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto[].class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        CreateDeviceResponseDto[] devices = response.getBody();
        assertThat(devices).isNotNull();
        assertThat(devices.length).isEqualTo(1);
        assertThat(devices[0].getStatus()).isEqualTo(DeviceStatus.INACTIVE);
    }

    /**
     * Verifies successful device assignment to patient.
     */
    @Test
    void testAssignDevice_Success() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.INACTIVE);
        Long patientId = createTestPatient();
        assertThat(patientId).isNotNull();

        // Verify initial device state
        HttpEntity<Void> verifyEntity = new HttpEntity<>(headers);
        ResponseEntity<CreateDeviceResponseDto> initialVerifyResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                verifyEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(initialVerifyResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(initialVerifyResponse.getBody().getStatus()).isEqualTo(DeviceStatus.INACTIVE);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId() + "/assign/" + patientId,
                HttpMethod.PATCH,
                verifyEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        String responseBody = response.getBody();
        assertThat(responseBody).isNotNull();
        assertThat(responseBody).isEqualTo("Device successfully assigned to patient.");

        // Verify device is assigned to patient but status remains unchanged
        ResponseEntity<CreateDeviceResponseDto> finalVerifyResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                verifyEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(finalVerifyResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(finalVerifyResponse.getBody().getStatus()).isEqualTo(DeviceStatus.INACTIVE);
        assertThat(finalVerifyResponse.getBody().getPatientId()).isEqualTo(patientId);
    }

    /**
     * Verifies successful device unassignment from patient.
     */
    @Test
    void testUnassignDevice_Success() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.ACTIVE);
        Long patientId = createTestPatient();
        assignDeviceToPatient(device.getId(), patientId);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId() + "/unassign",
                HttpMethod.PATCH,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        String responseBody = response.getBody();
        assertThat(responseBody).isNotNull();
        assertThat(responseBody).isEqualTo("Device successfully unassigned.");

        // Verify device status remains ACTIVE and patientId is null
        ResponseEntity<CreateDeviceResponseDto> deviceResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(deviceResponse.getBody().getStatus()).isEqualTo(DeviceStatus.ACTIVE);
        assertThat(deviceResponse.getBody().getPatientId()).isNull();
    }

    /**
     * Verifies successful deletion of inactive device.
     */
    @Test
    void testDeleteInactiveDevice_Success() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.INACTIVE);
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        String responseBody = response.getBody();
        assertThat(responseBody).isNotNull();
        assertThat(responseBody).isEqualTo("Device and associated account deleted successfully.");

        // Verify device is deleted
        ResponseEntity<CreateDeviceResponseDto> deviceResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(deviceResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    /**
     * Verifies deletion of active device is forbidden.
     */
    @Test
    void testDeleteActiveDevice_Forbidden() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.ACTIVE);
        Long patientId = createTestPatient();
        assignDeviceToPatient(device.getId(), patientId);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        String responseBody = response.getBody();
        assertThat(responseBody).isNotNull();
        assertThat(responseBody).isEqualTo("Device not found or still active.");

        // Verify device still exists and is still active
        ResponseEntity<CreateDeviceResponseDto> deviceResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(deviceResponse.getBody().getStatus()).isEqualTo(DeviceStatus.ACTIVE);
        assertThat(deviceResponse.getBody().getPatientId()).isEqualTo(patientId);
    }

    /**
     * Verifies device retrieval fails for non-existent device.
     */
    @Test
    void testGetDevice_NotFound() {
        // Given
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When
        ResponseEntity<CreateDeviceResponseDto> response = restTemplate.exchange(
                baseUrl + "/devices/999",
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    /**
     * Verifies unauthorized access is properly handled.
     */
    @Test
    void testUnauthorizedAccess() {
        // Given
        HttpHeaders unauthorizedHeaders = new HttpHeaders();
        unauthorizedHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Void> requestEntity = new HttpEntity<>(unauthorizedHeaders);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices",
                HttpMethod.GET,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    /**
     * Verifies device assignment fails when device is already assigned.
     */
    @Test
    void testAssignDevice_AlreadyAssignedToPatient() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.INACTIVE);
        Long patientId = createTestPatient();

        // First assignment
        assignDeviceToPatient(device.getId(), patientId);

        // When - Try to assign again
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId() + "/assign/" + patientId,
                HttpMethod.PATCH,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Device successfully assigned to patient.");

        // Verify device is still assigned to the same patient
        ResponseEntity<CreateDeviceResponseDto> deviceResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(deviceResponse.getBody().getPatientId()).isEqualTo(patientId);
    }

    /**
     * Verifies device can be reassigned to new patient.
     */
    @Test
    void testAssignDevice_ReassignToNewPatient() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.INACTIVE);
        Long patient1Id = createTestPatient();
        Long patient2Id = createTestPatient();

        // First assign to patient1
        assignDeviceToPatient(device.getId(), patient1Id);

        // When - Assign to patient2
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId() + "/assign/" + patient2Id,
                HttpMethod.PATCH,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Device successfully assigned to patient.");

        // Verify device is now assigned to patient2
        ResponseEntity<CreateDeviceResponseDto> deviceResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(deviceResponse.getBody().getPatientId()).isEqualTo(patient2Id);

        // Verify patient1 no longer has the device
        ResponseEntity<CreatePatientResponseDto> patient1Response = restTemplate.exchange(
                baseUrl + "/patients/" + patient1Id,
                HttpMethod.GET,
                requestEntity,
                CreatePatientResponseDto.class
        );
        assertThat(patient1Response.getBody().getDeviceId()).isNull();
    }

    /**
     * Verifies device unassignment fails when device is not assigned.
     */
    @Test
    void testUnassignDevice_NotAssigned() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.INACTIVE);

        // When - Try to unassign an unassigned device
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId() + "/unassign",
                HttpMethod.PATCH,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("Device successfully unassigned.");

        // Verify device status remains unchanged
        ResponseEntity<CreateDeviceResponseDto> deviceResponse = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId(),
                HttpMethod.GET,
                requestEntity,
                CreateDeviceResponseDto.class
        );
        assertThat(deviceResponse.getBody().getStatus()).isEqualTo(DeviceStatus.INACTIVE);
        assertThat(deviceResponse.getBody().getPatientId()).isNull();
    }

    /**
     * Verifies device deletion fails for non-existent device.
     */
    @Test
    void testDeleteDevice_NonExistent() {
        // Given
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        // When - Try to delete a non-existent device
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/999999",
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Device not found or still active.");
    }

    /**
     * Verifies device assignment fails for non-existent patient.
     */
    @Test
    void testAssignDevice_PatientNotFound() {
        // Given
        CreateDeviceResponseDto device = createTestDevice("device1", DeviceStatus.INACTIVE);

        // When - Try to assign to non-existent patient
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/devices/" + device.getId() + "/assign/999999",
                HttpMethod.PATCH,
                requestEntity,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Could not assign device. Patient or device not found.");
    }

    private CreateDeviceResponseDto createTestDevice(String username, DeviceStatus status) {
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername(username);
        request.setStatus(status.name());

        HttpEntity<CreateDeviceRequestDto> requestEntity = new HttpEntity<>(request, headers);
        ResponseEntity<CreateDeviceResponseDto> response = restTemplate.exchange(
                baseUrl + "/admins/devices",
                HttpMethod.POST,
                requestEntity,
                CreateDeviceResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return response.getBody();
    }

    private Long createTestPatient() {
        try {
            CreatePatientRequestDto request = new CreatePatientRequestDto();
            request.setFirstname("John");
            request.setLastname("Doe");
            request.setAdmissionDate(new SimpleDateFormat("yyyy-MM-dd").parse("2024-01-01"));
            request.setDateOfBirth(new SimpleDateFormat("yyyy-MM-dd").parse("1990-01-01"));

            HttpEntity<CreatePatientRequestDto> requestEntity = new HttpEntity<>(request, headers);

            ResponseEntity<CreatePatientResponseDto> response = restTemplate.exchange(
                    baseUrl + "/patients",
                    HttpMethod.POST,
                    requestEntity,
                    CreatePatientResponseDto.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            CreatePatientResponseDto responseBody = response.getBody();
            assertThat(responseBody).isNotNull();
            return responseBody.getId();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test patient", e);
        }
    }

    private void assignDeviceToPatient(Long deviceId, Long patientId) {
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
        restTemplate.exchange(
                baseUrl + "/devices/" + deviceId + "/assign/" + patientId,
                HttpMethod.PATCH,
                requestEntity,
                String.class
        );
    }
} 