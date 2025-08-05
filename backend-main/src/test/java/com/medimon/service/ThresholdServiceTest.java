package com.medimon.service;

import com.medimon.config.ContainerConfiguration;
import com.medimon.constants.ParameterType;
import com.medimon.dto.request.ThresholdRequestDto;
import com.medimon.entity.DefaultThreshold;
import com.medimon.entity.Patient;
import com.medimon.entity.Threshold;
import com.medimon.entity.VitalParameter;
import com.medimon.repository.DefaultThresholdRepository;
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
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link ThresholdService}.
 * Tests threshold management operations and parameter validation functionality.
 * Validates threshold updates, default value retrieval, and vital parameter relationships.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful operations and error handling for invalid scenarios.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class ThresholdServiceTest {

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
    private ThresholdService thresholdService;
    @Autowired
    private ThresholdRepository thresholdRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private VitalParameterRepository vitalParameterRepository;
    @Autowired
    private DefaultThresholdRepository defaultThresholdRepository;

    /**
     * Sets up the test environment before each test method.
     * Cleans the database and ensures vital parameters exist for threshold operations.
     */
    @BeforeEach
    void setUp() {
        thresholdRepository.deleteAll();
        patientRepository.deleteAll();
        vitalParameterRepository.deleteAll();
        // Ensure vital parameters exist
        for (ParameterType type : ParameterType.values()) {
            if (vitalParameterRepository.findByParameterType(type) == null) {
                vitalParameterRepository.save(new VitalParameter(type));
            }
        }
    }

    /**
     * Creates and saves a test patient with dummy data.
     *
     * @return the saved {@link Patient} instance.
     */
    private Patient createPatient() {
        Patient patient = new Patient();
        patient.setFirstname("John");
        patient.setLastname("Doe");
        patient.setAdmissionDate(new Date());
        patient.setDateOfBirth(new Date());
        return patientRepository.save(patient);
    }

    /**
     * Verifies successful threshold update with valid input data.
     * Tests that a threshold can be updated with new minimum and maximum values
     * for a specific vital parameter and patient combination.
     */
    @Test
    void testUpdateThreshold_Success() {
        // Create patient and threshold
        Patient patient = createPatient();
        VitalParameter vitalParameter = vitalParameterRepository.findByParameterType(ParameterType.TEMPERATURE);
        Threshold threshold = new Threshold(patient, vitalParameter);
        threshold.setMinValue(34.0);
        threshold.setMaxValue(38.0);
        threshold = thresholdRepository.save(threshold);

        ThresholdRequestDto req = new ThresholdRequestDto();
        req.setMinValue(35.0);
        req.setMaxValue(37.0);
        Threshold updated = thresholdService.updateThreshold(ParameterType.TEMPERATURE, patient.getId(), req);
        assertThat(updated).isNotNull();
        assertThat(updated.getMinValue()).isEqualTo(35.0);
        assertThat(updated.getMaxValue()).isEqualTo(37.0);
    }

    /**
     * Verifies that threshold update fails when patient not found.
     * Tests that attempting to update a threshold for a non-existent patient
     * returns null without throwing exceptions.
     */
    @Test
    void testUpdateThreshold_PatientNotFound() {
        ThresholdRequestDto req = new ThresholdRequestDto();
        req.setMinValue(35.0);
        req.setMaxValue(37.0);
        Threshold updated = thresholdService.updateThreshold(ParameterType.TEMPERATURE, 999L, req);
        assertThat(updated).isNull();
    }

    /**
     * Verifies that threshold update fails when vital parameter not found.
     * Tests that attempting to update a threshold for a non-existent vital parameter
     * returns null without throwing exceptions.
     */
    @Test
    void testUpdateThreshold_VitalParameterNotFound() {
        // Create patient
        Patient patient = createPatient();
        // Remove vital parameter
        VitalParameter vitalParameter = vitalParameterRepository.findByParameterType(ParameterType.ECG);
        if (vitalParameter != null) {
            vitalParameterRepository.delete(vitalParameter);
        }
        ThresholdRequestDto req = new ThresholdRequestDto();
        req.setMinValue(1.0);
        req.setMaxValue(2.0);
        Threshold updated = thresholdService.updateThreshold(ParameterType.ECG, patient.getId(), req);
        assertThat(updated).isNull();
    }

    /**
     * Verifies successful retrieval of default threshold values.
     * Tests that the service can retrieve predefined minimum and maximum values
     * for specific vital parameter types.
     */
    @Test
    void testGetDefaultMinMaxValue() {
        double min = thresholdService.getDefaultMinValue(ParameterType.TEMPERATURE);
        double max = thresholdService.getDefaultMaxValue(ParameterType.TEMPERATURE);
        assertThat(min).isEqualTo(34.0);
        assertThat(max).isEqualTo(38.0);
    }

    /**
     * Verifies that default threshold update fails when no matching thresholds exist.
     * Tests that attempting to update default thresholds when no thresholds
     * with default values exist returns null.
     */
    @Test
    @Transactional
    void testUpdateDefaultThreshold_NoMatchingThresholds() {
        defaultThresholdRepository.deleteByParameterType(ParameterType.PULSE);
        // No threshold with default values
        ThresholdRequestDto req = new ThresholdRequestDto();
        req.setMinValue(70.0);
        req.setMaxValue(110.0);
        DefaultThreshold updated = thresholdService.updateDefaultThreshold(ParameterType.PULSE, req);
        assertThat(updated).isNull();
    }

    /**
     * Verifies that all thresholds are successfully reset
     * for a valid patient to their corresponding default values.
     * Ensures that each threshold:
     */
    @Test
    @Transactional
    void testResetToDefaultThreshold_Success() {
        // create patient
        Patient patient = createPatient();

        // check if default threshold exits
        DefaultThreshold defaultThreshold = defaultThresholdRepository.findByParameterType(ParameterType.TEMPERATURE);
        if (defaultThreshold == null) {
            defaultThreshold = new DefaultThreshold(ParameterType.TEMPERATURE, 34.0, 38.0);
            defaultThresholdRepository.save(defaultThreshold);
        }

        // initialize vital paramter & threshold
        VitalParameter vitalParameter = vitalParameterRepository.findByParameterType(ParameterType.TEMPERATURE);
        Threshold threshold = new Threshold(patient, vitalParameter);
        threshold.setMinValue(30.0);
        threshold.setMaxValue(40.0);
        threshold.setDefault(false);
        threshold = thresholdRepository.save(threshold);

        // reset to default values
        List<Threshold> result = thresholdService.resetToDefaultThreshold(patient.getId());

        assertThat(result).isNotEmpty();
        Threshold updated = result.get(0);
        assertThat(updated.getMinValue()).isEqualTo(defaultThreshold.getMinValue());
        assertThat(updated.getMaxValue()).isEqualTo(defaultThreshold.getMaxValue());
        assertThat(updated.isDefault()).isTrue();
    }

    /**
     * Verifies that null is returned when invoked with a non-existent patient ID.
     */
    @Test
    void testResetToDefaultThreshold_PatientNotFound() {
        var result = thresholdService.resetToDefaultThreshold(999L);
        assertThat(result).isNull();
    }
}