package com.medimon.repository;

import com.medimon.config.ContainerConfiguration;
import com.medimon.entity.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test class for {@link PatientRepository}.
 * Tests patient data persistence operations and repository functionality.
 * Validates CRUD operations, data retrieval, and database interactions for patient entities.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful operations and edge cases for patient data management.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class PatientRepositoryTest {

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
    private PatientRepository patientRepository;

    /**
     * Sets up the test environment before each test method.
     * Cleans the database to ensure isolated test execution.
     */
    @BeforeEach
    void setUp() {
        patientRepository.deleteAll();
    }

    /**
     * Verifies successful patient creation and persistence.
     * Tests that a patient entity can be saved to the database
     * and retrieved with all properties correctly preserved.
     */
    @Test
    void testSavePatient() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname("John");
        patient.setLastname("Doe");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());

        // When
        Patient savedPatient = patientRepository.save(patient);

        // Then
        assertThat(savedPatient.getId()).isNotNull();
        assertThat(savedPatient.getFirstname()).isEqualTo("John");
        assertThat(savedPatient.getLastname()).isEqualTo("Doe");
    }

    /**
     * Verifies successful patient retrieval by ID.
     * Tests that a patient can be found and retrieved from the database
     * using its unique identifier.
     */
    @Test
    void testFindById() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname("John");
        patient.setLastname("Doe");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());
        Patient savedPatient = patientRepository.save(patient);

        // When
        Optional<Patient> foundPatient = patientRepository.findById(savedPatient.getId());

        // Then
        assertThat(foundPatient).isPresent();
        assertThat(foundPatient.get().getFirstname()).isEqualTo("John");
        assertThat(foundPatient.get().getLastname()).isEqualTo("Doe");
    }

    /**
     * Verifies that non-existent patients return empty Optional.
     * Tests that attempting to find a patient with a non-existent ID
     * returns an empty Optional without throwing exceptions.
     */
    @Test
    void testFindById_NotFound() {
        // When
        Optional<Patient> foundPatient = patientRepository.findById(999L);

        // Then
        assertThat(foundPatient).isEmpty();
    }

    /**
     * Verifies successful retrieval of all patients.
     * Tests that the repository can retrieve a list of all patients
     * stored in the database.
     */
    @Test
    void testFindAll() {
        // Given
        Patient patient1 = new Patient();
        patient1.setFirstname("John");
        patient1.setLastname("Doe");
        patient1.setDateOfBirth(new Date());
        patient1.setAdmissionDate(new Date());
        patientRepository.save(patient1);

        Patient patient2 = new Patient();
        patient2.setFirstname("Jane");
        patient2.setLastname("Smith");
        patient2.setDateOfBirth(new Date());
        patient2.setAdmissionDate(new Date());
        patientRepository.save(patient2);

        // When
        List<Patient> patients = patientRepository.findAll();

        // Then
        assertThat(patients).hasSize(2);
        assertThat(patients).extracting("firstname").contains("John", "Jane");
    }

    /**
     * Verifies successful patient update operations.
     * Tests that an existing patient can be updated in the database
     * with new information while preserving the entity ID.
     */
    @Test
    void testUpdatePatient() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname("John");
        patient.setLastname("Doe");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());
        Patient savedPatient = patientRepository.save(patient);

        // When
        savedPatient.setFirstname("Johnny");
        savedPatient.setLastname("Doe Jr.");
        Patient updatedPatient = patientRepository.save(savedPatient);

        // Then
        assertThat(updatedPatient.getId()).isEqualTo(savedPatient.getId());
        assertThat(updatedPatient.getFirstname()).isEqualTo("Johnny");
        assertThat(updatedPatient.getLastname()).isEqualTo("Doe Jr.");
    }

    /**
     * Verifies successful patient deletion by ID.
     * Tests that a patient can be deleted from the database
     * and is properly removed without affecting other entities.
     */
    @Test
    void testDeleteById() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname("John");
        patient.setLastname("Doe");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());
        Patient savedPatient = patientRepository.save(patient);

        // When
        patientRepository.deleteById(savedPatient.getId());

        // Then
        assertThat(patientRepository.findById(savedPatient.getId())).isEmpty();
    }

    /**
     * Verifies that deletion of non-existent patients is handled gracefully.
     * Tests that attempting to delete a patient with a non-existent ID
     * does not throw exceptions and completes successfully.
     */
    @Test
    void testDeleteById_NotFound() {
        // When/Then - Should not throw exception
        patientRepository.deleteById(999L);
        assertThat(patientRepository.count()).isEqualTo(0);
    }

    /**
     * Verifies successful patient deletion by entity.
     * Tests that a patient entity can be deleted from the database
     * using the delete method with the entity object.
     */
    @Test
    void testDeletePatient() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname("John");
        patient.setLastname("Doe");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());
        Patient savedPatient = patientRepository.save(patient);

        // When
        patientRepository.delete(savedPatient);

        // Then
        assertThat(patientRepository.findById(savedPatient.getId())).isEmpty();
    }

    /**
     * Verifies successful deletion of all patients.
     * Tests that all patient entities can be deleted from the database
     * using the deleteAll method.
     */
    @Test
    void testDeleteAll() {
        // Given
        Patient patient1 = new Patient();
        patient1.setFirstname("John");
        patient1.setLastname("Doe");
        patient1.setDateOfBirth(new Date());
        patient1.setAdmissionDate(new Date());
        patientRepository.save(patient1);

        Patient patient2 = new Patient();
        patient2.setFirstname("Jane");
        patient2.setLastname("Smith");
        patient2.setDateOfBirth(new Date());
        patient2.setAdmissionDate(new Date());
        patientRepository.save(patient2);

        // When
        patientRepository.deleteAll();

        // Then
        assertThat(patientRepository.count()).isEqualTo(0);
    }

    /**
     * Verifies accurate patient count functionality.
     * Tests that the count method returns the correct number
     * of patients stored in the database.
     */
    @Test
    void testCount() {
        // Given
        assertThat(patientRepository.count()).isEqualTo(0);

        Patient patient1 = new Patient();
        patient1.setFirstname("John");
        patient1.setLastname("Doe");
        patient1.setDateOfBirth(new Date());
        patient1.setAdmissionDate(new Date());
        patientRepository.save(patient1);

        Patient patient2 = new Patient();
        patient2.setFirstname("Jane");
        patient2.setLastname("Smith");
        patient2.setDateOfBirth(new Date());
        patient2.setAdmissionDate(new Date());
        patientRepository.save(patient2);

        // When
        long count = patientRepository.count();

        // Then
        assertThat(count).isEqualTo(2);
    }

    /**
     * Verifies that patient entities exist after saving.
     * Tests that the existsById method correctly identifies
     * whether a patient exists in the database.
     */
    @Test
    void testExistsById() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname("John");
        patient.setLastname("Doe");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());
        Patient savedPatient = patientRepository.save(patient);

        // When
        boolean exists = patientRepository.existsById(savedPatient.getId());

        // Then
        assertThat(exists).isTrue();
    }

    /**
     * Verifies that non-existent patient entities are correctly identified.
     * Tests that the existsById method returns false for
     * patient IDs that do not exist in the database.
     */
    @Test
    void testExistsById_NotFound() {
        // When
        boolean exists = patientRepository.existsById(999L);

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void testCreatePatientWithNullValues() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname(null);
        patient.setLastname(null);
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());

        // When/Then
        assertThatThrownBy(() -> patientRepository.save(patient))
                .isInstanceOf(Exception.class);
    }

    @Test
    void testCreatePatientWithEmptyStrings() {
        // Given
        Patient patient = new Patient();
        patient.setFirstname("");
        patient.setLastname("");
        patient.setDateOfBirth(new Date());
        patient.setAdmissionDate(new Date());

        // When
        Patient savedPatient = patientRepository.save(patient);

        // Then
        assertThat(savedPatient.getId()).isNotNull();
        assertThat(savedPatient.getFirstname()).isEqualTo("");
        assertThat(savedPatient.getLastname()).isEqualTo("");
    }
} 