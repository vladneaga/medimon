package com.medimon.repository;

import com.medimon.constants.ParameterType;
import com.medimon.entity.Patient;
import com.medimon.entity.Threshold;
import com.medimon.entity.VitalParameter;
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
 * Test class for {@link ThresholdRepository}.
 * Tests CRUD operations and specific repository methods for Threshold entities.
 * Uses TestContainers with PostgreSQL for database testing.
 */
@DataJpaTest
@Testcontainers
class ThresholdRepositoryTest {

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
    private ThresholdRepository thresholdRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private VitalParameterRepository vitalParameterRepository;

    private Patient testPatient;
    private VitalParameter testVitalParameter;

    @BeforeEach
    void setUp() {
        thresholdRepository.deleteAll();
        patientRepository.deleteAll();
        vitalParameterRepository.deleteAll();

        // Create test patient
        testPatient = new Patient();
        testPatient.setFirstname("John");
        testPatient.setLastname("Doe");
        testPatient.setDateOfBirth(new Date());
        testPatient.setAdmissionDate(new Date());
        testPatient = patientRepository.save(testPatient);

        // Create test vital parameter
        testVitalParameter = new VitalParameter(ParameterType.TEMPERATURE);
        testVitalParameter = vitalParameterRepository.save(testVitalParameter);
    }

    @Test
    void testCreateThreshold() {
        // Given
        Threshold threshold = new Threshold();
        threshold.setPatient(testPatient);
        threshold.setVitalParameter(testVitalParameter);
        threshold.setMinValue(35.0);
        threshold.setMaxValue(37.0);

        // When
        Threshold savedThreshold = thresholdRepository.save(threshold);

        // Then
        assertThat(savedThreshold.getId()).isNotNull();
        assertThat(savedThreshold.getMinValue()).isEqualTo(35.0);
        assertThat(savedThreshold.getMaxValue()).isEqualTo(37.0);
    }

    @Test
    void testFindByPatientIdAndVitalParameter() {
        // Given
        Threshold threshold = new Threshold();
        threshold.setPatient(testPatient);
        threshold.setVitalParameter(testVitalParameter);
        threshold.setMinValue(35.0);
        threshold.setMaxValue(37.0);
        thresholdRepository.save(threshold);

        // When
        Threshold foundThreshold = thresholdRepository.findByPatientIdAndVitalParameter(
                testPatient.getId(), testVitalParameter);

        // Then
        assertThat(foundThreshold).isNotNull();
        assertThat(foundThreshold.getMinValue()).isEqualTo(35.0);
        assertThat(foundThreshold.getMaxValue()).isEqualTo(37.0);
    }

    @Test
    void testFindByVitalParameter() {
        // Given
        Threshold threshold1 = new Threshold();
        threshold1.setPatient(testPatient);
        threshold1.setVitalParameter(testVitalParameter);
        threshold1.setMinValue(35.0);
        threshold1.setMaxValue(37.0);
        thresholdRepository.save(threshold1);

        Patient patient2 = new Patient();
        patient2.setFirstname("Jane");
        patient2.setLastname("Smith");
        patient2.setDateOfBirth(new Date());
        patient2.setAdmissionDate(new Date());
        patient2 = patientRepository.save(patient2);

        Threshold threshold2 = new Threshold();
        threshold2.setPatient(patient2);
        threshold2.setVitalParameter(testVitalParameter);
        threshold2.setMinValue(36.0);
        threshold2.setMaxValue(38.0);
        thresholdRepository.save(threshold2);

        // When
        List<Threshold> thresholds = thresholdRepository.findByVitalParameter(testVitalParameter);

        // Then
        assertThat(thresholds).hasSize(2);
        assertThat(thresholds).extracting("minValue").contains(35.0, 36.0);
    }

    @Test
    void testUpdateThreshold() {
        // Given
        Threshold threshold = new Threshold();
        threshold.setPatient(testPatient);
        threshold.setVitalParameter(testVitalParameter);
        threshold.setMinValue(35.0);
        threshold.setMaxValue(37.0);
        Threshold savedThreshold = thresholdRepository.save(threshold);

        // When
        savedThreshold.setMinValue(34.0);
        savedThreshold.setMaxValue(38.0);
        Threshold updatedThreshold = thresholdRepository.save(savedThreshold);

        // Then
        assertThat(updatedThreshold.getMinValue()).isEqualTo(34.0);
        assertThat(updatedThreshold.getMaxValue()).isEqualTo(38.0);
    }

    @Test
    void testDeleteThreshold() {
        // Given
        Threshold threshold = new Threshold();
        threshold.setPatient(testPatient);
        threshold.setVitalParameter(testVitalParameter);
        threshold.setMinValue(35.0);
        threshold.setMaxValue(37.0);
        Threshold savedThreshold = thresholdRepository.save(threshold);

        // When
        thresholdRepository.delete(savedThreshold);

        // Then
        Threshold foundThreshold = thresholdRepository.findByPatientIdAndVitalParameter(
                testPatient.getId(), testVitalParameter);
        assertThat(foundThreshold).isNull();
    }
} 