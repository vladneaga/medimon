package com.medimon.service;

import com.medimon.config.ContainerConfiguration;
import com.medimon.constants.DeviceStatus;
import com.medimon.dto.request.CreateDeviceRequestDto;
import com.medimon.entity.Account;
import com.medimon.entity.Device;
import com.medimon.entity.Patient;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.DeviceRepository;
import com.medimon.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link DeviceService}.
 * Tests device management operations and assignment functionality.
 * Validates device creation, status management, patient assignment, and device lifecycle operations.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful operations and error handling for invalid scenarios.
 */
@SpringBootTest
@Import({ContainerConfiguration.class, DeviceService.class, BCryptPasswordEncoder.class})
@EnabledIfDockerAvailable
@Testcontainers
class DeviceServiceTest {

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

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PatientRepository patientRepository;

    /**
     * Sets up the test environment before each test method.
     * Cleans the database to ensure isolated test execution.
     */
    @BeforeEach
    void setUp() {
        patientRepository.deleteAll();
        deviceRepository.deleteAll();
        accountRepository.deleteAll();
    }

    /**
     * Verifies successful device creation with valid input data.
     * Tests that a device can be created with proper username, password,
     * status, and role assignment.
     */
    @Test
    void testCreateDevice_Success() {
        // Given
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername("device1");
        request.setStatus("active");

        // When
        Account result = deviceService.createDevice(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("device1");
        assertThat(result.getRole()).isEqualTo("ROLE_DEVICE");
        assertThat(result.getDevice().getStatus()).isEqualTo(DeviceStatus.ACTIVE);
    }

    /**
     * Verifies that duplicate device usernames are handled appropriately.
     * Tests that attempting to create a device with an existing username
     * returns null and prevents duplicate device creation.
     */
    @Test
    void testCreateDevice_DuplicateUsername() {
        // Given
        CreateDeviceRequestDto request1 = new CreateDeviceRequestDto();
        request1.setUsername("device1");
        request1.setStatus("active");
        deviceService.createDevice(request1);

        CreateDeviceRequestDto request2 = new CreateDeviceRequestDto();
        request2.setUsername("device1");
        request2.setStatus("inactive");

        // When
        Account result = deviceService.createDevice(request2);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies successful device editing with valid input data.
     * Tests that an existing device can be updated with new username,
     * password, and status information.
     */
    @Test
    void testEditDevice_Success() {
        // Given
        CreateDeviceRequestDto createRequest = new CreateDeviceRequestDto();
        createRequest.setUsername("device1");
        createRequest.setStatus("active");
        Account device = deviceService.createDevice(createRequest);

        CreateDeviceRequestDto editRequest = new CreateDeviceRequestDto();
        editRequest.setUsername("device1_updated");
        editRequest.setStatus("inactive");

        // When
        Account result = deviceService.editDevice(device.getDevice().getId(), editRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("device1_updated");
        assertThat(result.getDevice().getStatus()).isEqualTo(DeviceStatus.INACTIVE);
    }

    /**
     * Verifies that editing non-existent devices returns null.
     * Tests that attempting to edit a device that doesn't exist
     * returns null without throwing exceptions.
     */
    @Test
    void testEditDevice_NotFound() {
        // Given
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername("device1");
        request.setStatus("active");

        // When
        Account result = deviceService.editDevice(999L, request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies successful retrieval of all devices.
     * Tests that the service can retrieve a list of all devices
     * regardless of their status.
     */
    @Test
    void testGetDevices() {
        // Given
        CreateDeviceRequestDto request1 = new CreateDeviceRequestDto();
        request1.setUsername("device1");
        request1.setStatus("active");
        deviceService.createDevice(request1);

        CreateDeviceRequestDto request2 = new CreateDeviceRequestDto();
        request2.setUsername("device2");
        request2.setStatus("inactive");
        deviceService.createDevice(request2);

        // When
        List<Device> devices = deviceService.getDevices();

        // Then
        assertThat(devices).hasSize(2);
    }

    /**
     * Verifies successful retrieval of a specific device by ID.
     * Tests that a device can be found and retrieved using its unique identifier.
     */
    @Test
    void testGetDevice() {
        // Given
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername("device1");
        request.setStatus("active");
        Account device = deviceService.createDevice(request);

        // When
        Optional<Device> result = deviceService.getDevice(device.getDevice().getId());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getStatus()).isEqualTo(DeviceStatus.ACTIVE);
    }

    /**
     * Verifies successful deletion of inactive devices.
     * Tests that inactive devices can be deleted from the system
     * and are properly removed from the database.
     */
    @Test
    void testDeleteInactiveDeviceById() {
        // Given
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername("device1");
        request.setStatus("inactive");
        Account device = deviceService.createDevice(request);

        // When
        boolean result = deviceService.deleteInactiveDeviceById(device.getDevice().getId());

        // Then
        assertThat(result).isTrue();
        assertThat(deviceRepository.findById(device.getDevice().getId())).isEmpty();
    }

    /**
     * Verifies that active devices cannot be deleted.
     * Tests that attempting to delete an active device returns false
     * and the device remains in the database.
     */
    @Test
    void testDeleteInactiveDeviceById_ActiveDevice() {
        // Given
        CreateDeviceRequestDto request = new CreateDeviceRequestDto();
        request.setUsername("device1");
        request.setStatus("active");
        Account device = deviceService.createDevice(request);

        // When
        boolean result = deviceService.deleteInactiveDeviceById(device.getDevice().getId());

        // Then
        assertThat(result).isFalse();
        assertThat(deviceRepository.findById(device.getDevice().getId())).isPresent();
    }

    /**
     * Verifies successful retrieval of active devices only.
     * Tests that the service can filter and return only devices
     * with ACTIVE status.
     */
    @Test
    void testGetActiveDevices() {
        // Given
        CreateDeviceRequestDto request1 = new CreateDeviceRequestDto();
        request1.setUsername("device1");
        request1.setStatus("active");
        deviceService.createDevice(request1);

        CreateDeviceRequestDto request2 = new CreateDeviceRequestDto();
        request2.setUsername("device2");
        request2.setStatus("inactive");
        deviceService.createDevice(request2);

        // When
        List<Device> activeDevices = deviceService.getActiveDevices();

        // Then
        assertThat(activeDevices).hasSize(1);
        assertThat(activeDevices.get(0).getStatus()).isEqualTo(DeviceStatus.ACTIVE);
    }

    /**
     * Verifies successful retrieval of inactive devices only.
     * Tests that the service can filter and return only devices
     * with INACTIVE status.
     */
    @Test
    void testGetInactiveDevices() {
        // Given
        CreateDeviceRequestDto request1 = new CreateDeviceRequestDto();
        request1.setUsername("device1");
        request1.setStatus("active");
        deviceService.createDevice(request1);

        CreateDeviceRequestDto request2 = new CreateDeviceRequestDto();
        request2.setUsername("device2");
        request2.setStatus("inactive");
        deviceService.createDevice(request2);

        // When
        List<Device> inactiveDevices = deviceService.getInactiveDevices();

        // Then
        assertThat(inactiveDevices).hasSize(1);
        assertThat(inactiveDevices.get(0).getStatus()).isEqualTo(DeviceStatus.INACTIVE);
    }

    /**
     * Verifies that device assignment fails when patient or device not found.
     * Tests that attempting to assign a device to a non-existent patient
     * or assign a non-existent device returns false.
     */
    @Test
    void testAssignDevice_PatientOrDeviceNotFound() {
        // When
        boolean result = deviceService.assignDevice(999L, 999L);

        // Then
        assertThat(result).isFalse();
    }

    /**
     * Verifies that device release fails when device not found.
     * Tests that attempting to release a non-existent device returns false.
     */
    @Test
    void testReleaseDevice_NotFound() {
        // When
        boolean result = deviceService.releaseDevice(999L);

        // Then
        assertThat(result).isFalse();
    }
} 