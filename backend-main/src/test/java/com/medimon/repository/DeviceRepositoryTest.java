package com.medimon.repository;

import com.medimon.constants.DeviceStatus;
import com.medimon.entity.Account;
import com.medimon.entity.Device;
import com.medimon.entity.Patient;
import com.medimon.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests DeviceRepository functionality for device data persistence operations.
 * Validates CRUD operations and status-based query methods.
 */
@DataJpaTest
@Testcontainers
class DeviceRepositoryTest {

    private static int usernameCounter = 0;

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
    private DeviceRepository deviceRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @BeforeEach
    void setUp() {
        deviceRepository.deleteAll();
        accountRepository.deleteAll();
        userRepository.deleteAll();
        patientRepository.deleteAll();
    }

    /**
     * Verifies successful device creation with proper data persistence.
     */
    @Test
    void testCreateDevice() {
        // Given
        User user = createTestUser();
        Account account = createTestAccount(user);
        Device device = new Device();
        device.setStatus(DeviceStatus.ACTIVE);
        device.setAccount(account);

        // When
        Device savedDevice = deviceRepository.save(device);

        // Then
        assertThat(savedDevice.getId()).isNotNull();
        assertThat(savedDevice.getStatus()).isEqualTo(DeviceStatus.ACTIVE);
        assertThat(savedDevice.getAccount()).isEqualTo(account);
    }

    /**
     * Verifies successful device retrieval by ID.
     */
    @Test
    void testFindById() {
        // Given
        User user = createTestUser();
        Account account = createTestAccount(user);
        Device device = new Device();
        device.setStatus(DeviceStatus.ACTIVE);
        device.setAccount(account);
        Device savedDevice = deviceRepository.save(device);

        // When
        Optional<Device> foundDevice = deviceRepository.findById(savedDevice.getId());

        // Then
        assertThat(foundDevice).isPresent();
        assertThat(foundDevice.get().getStatus()).isEqualTo(DeviceStatus.ACTIVE);
    }

    /**
     * Verifies successful device update with modified status.
     */
    @Test
    void testUpdateDevice() {
        // Given
        User user = createTestUser();
        Account account = createTestAccount(user);
        Device device = new Device();
        device.setStatus(DeviceStatus.ACTIVE);
        device.setAccount(account);
        Device savedDevice = deviceRepository.save(device);

        // When
        savedDevice.setStatus(DeviceStatus.INACTIVE);
        Device updatedDevice = deviceRepository.save(savedDevice);

        // Then
        assertThat(updatedDevice.getStatus()).isEqualTo(DeviceStatus.INACTIVE);
    }

    /**
     * Verifies successful device deletion from database.
     */
    @Test
    void testDeleteDevice() {
        // Given
        User user = createTestUser();
        Account account = createTestAccount(user);
        Device device = new Device();
        device.setStatus(DeviceStatus.ACTIVE);
        device.setAccount(account);
        Device savedDevice = deviceRepository.save(device);

        // When
        deviceRepository.delete(savedDevice);

        // Then
        Optional<Device> foundDevice = deviceRepository.findById(savedDevice.getId());
        assertThat(foundDevice).isEmpty();
    }

    /**
     * Verifies successful retrieval of active devices only.
     */
    @Test
    void testFindByStatusActive() {
        // Given
        User user1 = createTestUser();
        User user2 = createTestUser();
        Account account1 = createTestAccount(user1);
        Account account2 = createTestAccount(user2);

        Device activeDevice = new Device();
        activeDevice.setStatus(DeviceStatus.ACTIVE);
        activeDevice.setAccount(account1);
        deviceRepository.save(activeDevice);

        Device inactiveDevice = new Device();
        inactiveDevice.setStatus(DeviceStatus.INACTIVE);
        inactiveDevice.setAccount(account2);
        deviceRepository.save(inactiveDevice);

        // When
        List<Device> activeDevices = deviceRepository.findByStatus(DeviceStatus.ACTIVE);

        // Then
        assertThat(activeDevices).hasSize(1);
        assertThat(activeDevices.get(0).getStatus()).isEqualTo(DeviceStatus.ACTIVE);
    }

    /**
     * Verifies successful retrieval of inactive devices only.
     */
    @Test
    void testFindByStatusInactive() {
        // Given
        User user1 = createTestUser();
        User user2 = createTestUser();
        Account account1 = createTestAccount(user1);
        Account account2 = createTestAccount(user2);

        Device activeDevice = new Device();
        activeDevice.setStatus(DeviceStatus.ACTIVE);
        activeDevice.setAccount(account1);
        deviceRepository.save(activeDevice);

        Device inactiveDevice = new Device();
        inactiveDevice.setStatus(DeviceStatus.INACTIVE);
        inactiveDevice.setAccount(account2);
        deviceRepository.save(inactiveDevice);

        // When
        List<Device> inactiveDevices = deviceRepository.findByStatus(DeviceStatus.INACTIVE);

        // Then
        assertThat(inactiveDevices).hasSize(1);
        assertThat(inactiveDevices.get(0).getStatus()).isEqualTo(DeviceStatus.INACTIVE);
    }

    /**
     * Verifies successful device assignment to patient.
     */
    @Test
    void testAssignDeviceToPatient() {
        // Given
        User user = createTestUser();
        Account account = createTestAccount(user);
        Patient patient = createTestPatient();

        Device device = new Device();
        device.setStatus(DeviceStatus.ACTIVE);
        device.setAccount(account);
        device.setPatient(patient);
        Device savedDevice = deviceRepository.save(device);

        // When
        Optional<Device> foundDevice = deviceRepository.findById(savedDevice.getId());

        // Then
        assertThat(foundDevice).isPresent();
        assertThat(foundDevice.get().getPatient()).isEqualTo(patient);
    }

    /**
     * Verifies successful device unassignment from patient.
     */
    @Test
    void testUnassignDeviceFromPatient() {
        // Given
        User user = createTestUser();
        Account account = createTestAccount(user);
        Patient patient = createTestPatient();

        Device device = new Device();
        device.setStatus(DeviceStatus.ACTIVE);
        device.setAccount(account);
        device.setPatient(patient);
        Device savedDevice = deviceRepository.save(device);

        // When
        savedDevice.setPatient(null);
        Device updatedDevice = deviceRepository.save(savedDevice);

        // Then
        assertThat(updatedDevice.getPatient()).isNull();
    }

    /**
     * Verifies empty result when searching for non-existent device.
     */
    @Test
    void testFindByIdNotFound() {
        // When
        Optional<Device> foundDevice = deviceRepository.findById(999L);

        // Then
        assertThat(foundDevice).isEmpty();
    }

    /**
     * Verifies successful retrieval of all devices.
     */
    @Test
    void testFindAll() {
        // Given
        User user1 = createTestUser();
        User user2 = createTestUser();
        Account account1 = createTestAccount(user1);
        Account account2 = createTestAccount(user2);

        Device device1 = new Device();
        device1.setStatus(DeviceStatus.ACTIVE);
        device1.setAccount(account1);
        deviceRepository.save(device1);

        Device device2 = new Device();
        device2.setStatus(DeviceStatus.INACTIVE);
        device2.setAccount(account2);
        deviceRepository.save(device2);

        // When
        List<Device> allDevices = deviceRepository.findAll();

        // Then
        assertThat(allDevices).hasSize(2);
    }

    private User createTestUser() {
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        return userRepository.save(user);
    }

    private Account createTestAccount(User user) {
        Account account = new Account();
        account.setUsername("testuser" + (++usernameCounter));
        account.setPassword("password123");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        account.setUser(user);
        return accountRepository.save(account);
    }

    private Patient createTestPatient() {
        Patient patient = new Patient();
        patient.setFirstname("Test");
        patient.setLastname("Patient");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());
        return patientRepository.save(patient);
    }
} 