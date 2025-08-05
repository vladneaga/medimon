package com.medimon.service;

import com.medimon.config.ContainerConfiguration;
import com.medimon.constants.ParameterType;
import com.medimon.dto.request.CreatePatientRequestDto;
import com.medimon.entity.Patient;
import com.medimon.entity.VitalParameter;
import com.medimon.repository.PatientRepository;
import com.medimon.repository.ThresholdRepository;
import com.medimon.repository.VitalParameterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link PatientService}.
 * Tests patient management operations and data persistence functionality.
 * Validates patient creation, editing, deletion, and threshold initialization.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful operations and error handling for invalid input scenarios.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class PatientServiceTest {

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
    private PatientService patientService;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private VitalParameterRepository vitalParameterRepository;

    @Autowired
    private ThresholdRepository thresholdRepository;

    /**
     * Sets up the test environment before each test method.
     * Cleans the database and ensures vital parameters exist for threshold initialization.
     */
    @BeforeEach
    void setUp() {
        patientRepository.deleteAll();
        vitalParameterRepository.deleteAll();
        thresholdRepository.deleteAll();

        // Ensure vital parameters exist - only create those that have default values in ThresholdService
        // ThresholdService only initializes PULSE, TEMPERATURE, and OXIMETRY, not ECG
        vitalParameterRepository.save(new VitalParameter(ParameterType.PULSE));
        vitalParameterRepository.save(new VitalParameter(ParameterType.TEMPERATURE));
        vitalParameterRepository.save(new VitalParameter(ParameterType.OXIMETRY));
    }

    /**
     * Verifies successful patient creation with valid input data.
     * Tests that a patient can be created with proper personal information
     * and that default thresholds are automatically initialized.
     */
    @Test
    void testCreatePatient_Success() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(new Date());

        // When
        Patient result = patientService.createPatient(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getFirstname()).isEqualTo("John");
        assertThat(result.getLastname()).isEqualTo("Doe");
        assertThat(result.getThresholds()).hasSize(3); // Only PULSE, TEMPERATURE, OXIMETRY have default values
    }

    /**
     * Verifies that patient creation fails when firstname is null.
     * Tests that the service returns null when required firstname field is missing.
     */
    @Test
    void testCreatePatient_NullFirstname() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname(null);
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(new Date());

        // When
        Patient result = patientService.createPatient(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that patient creation fails when lastname is null.
     * Tests that the service returns null when required lastname field is missing.
     */
    @Test
    void testCreatePatient_NullLastname() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname(null);
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(new Date());

        // When
        Patient result = patientService.createPatient(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that patient creation fails when date of birth is null.
     * Tests that the service returns null when required date of birth field is missing.
     */
    @Test
    void testCreatePatient_NullDateOfBirth() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(null);
        request.setAdmissionDate(new Date());

        // When
        Patient result = patientService.createPatient(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that patient creation fails when admission date is null.
     * Tests that the service returns null when required admission date field is missing.
     */
    @Test
    void testCreatePatient_NullAdmissionDate() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(null);

        // When
        Patient result = patientService.createPatient(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies successful retrieval of all patients.
     * Tests that the service can retrieve a list of all patients
     * with their personal information correctly populated.
     */
    @Test
    void testGetPatients() {
        // Given
        CreatePatientRequestDto request1 = new CreatePatientRequestDto();
        request1.setFirstname("John");
        request1.setLastname("Doe");
        request1.setDateOfBirth(new Date());
        request1.setAdmissionDate(new Date());
        patientService.createPatient(request1);

        CreatePatientRequestDto request2 = new CreatePatientRequestDto();
        request2.setFirstname("Jane");
        request2.setLastname("Smith");
        request2.setDateOfBirth(new Date());
        request2.setAdmissionDate(new Date());
        patientService.createPatient(request2);

        // When
        List<Patient> patients = patientService.getPatients();

        // Then
        assertThat(patients).hasSize(2);
        assertThat(patients).extracting("firstname").contains("John", "Jane");
    }

    /**
     * Verifies successful retrieval of a specific patient by ID.
     * Tests that a patient can be found and retrieved using its unique identifier.
     */
    @Test
    void testGetPatient() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(new Date());
        Patient createdPatient = patientService.createPatient(request);

        // When
        Optional<Patient> result = patientService.getPatient(createdPatient.getId());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFirstname()).isEqualTo("John");
        assertThat(result.get().getLastname()).isEqualTo("Doe");
    }

    /**
     * Verifies successful patient editing with valid input data.
     * Tests that an existing patient can be updated with new personal information
     * while preserving the patient's ID and relationships.
     */
    @Test
    void testEditPatient() {
        // Given
        CreatePatientRequestDto createRequest = new CreatePatientRequestDto();
        createRequest.setFirstname("John");
        createRequest.setLastname("Doe");
        createRequest.setDateOfBirth(new Date());
        createRequest.setAdmissionDate(new Date());
        Patient createdPatient = patientService.createPatient(createRequest);

        CreatePatientRequestDto editRequest = new CreatePatientRequestDto();
        editRequest.setFirstname("Johnny");
        editRequest.setLastname("Doe Jr.");
        editRequest.setDateOfBirth(new Date());
        editRequest.setAdmissionDate(new Date());

        // When
        Patient result = patientService.editPatient(createdPatient.getId(), editRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getFirstname()).isEqualTo("Johnny");
        assertThat(result.getLastname()).isEqualTo("Doe Jr.");
    }

    /**
     * Verifies that editing non-existent patients returns null.
     * Tests that attempting to edit a patient that doesn't exist
     * returns null without throwing exceptions.
     */
    @Test
    void testEditPatient_NotFound() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(new Date());

        // When
        Patient result = patientService.editPatient(999L, request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies successful patient deletion by ID.
     * Tests that a patient can be deleted from the system
     * and is properly removed from the database.
     */
    @Test
    void testDeletePatientById() {
        // Given
        CreatePatientRequestDto request = new CreatePatientRequestDto();
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());
        request.setAdmissionDate(new Date());
        Patient createdPatient = patientService.createPatient(request);

        // When
        boolean result = patientService.deletePatientById(createdPatient.getId());

        // Then
        assertThat(result).isTrue();
        assertThat(patientRepository.findById(createdPatient.getId())).isEmpty();
    }

    /**
     * Verifies that deleting non-existent patients returns false.
     * Tests that attempting to delete a patient that doesn't exist
     * returns false without throwing exceptions.
     */
    @Test
    void testDeletePatientById_NotFound() {
        // When
        boolean result = patientService.deletePatientById(999L);

        // Then
        assertThat(result).isFalse();
    }
}
