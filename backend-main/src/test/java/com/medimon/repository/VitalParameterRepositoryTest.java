package com.medimon.repository;

import com.medimon.constants.ParameterType;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests VitalParameterRepository functionality for vital parameter type management.
 * Validates CRUD operations and parameter type-specific query methods.
 */
@DataJpaTest
@Testcontainers
class VitalParameterRepositoryTest {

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
    private VitalParameterRepository vitalParameterRepository;

    @BeforeEach
    void setUp() {
        vitalParameterRepository.deleteAll();
    }

    /**
     * Verifies successful vital parameter creation with parameter type.
     */
    @Test
    void testCreateVitalParameter() {
        // Given
        VitalParameter vitalParameter = new VitalParameter(ParameterType.TEMPERATURE);

        // When
        VitalParameter savedVitalParameter = vitalParameterRepository.save(vitalParameter);

        // Then
        assertThat(savedVitalParameter.getId()).isNotNull();
        assertThat(savedVitalParameter.getParameterType()).isEqualTo(ParameterType.TEMPERATURE);
    }

    /**
     * Verifies successful vital parameter retrieval by ID.
     */
    @Test
    void testFindById() {
        // Given
        VitalParameter vitalParameter = new VitalParameter(ParameterType.TEMPERATURE);
        VitalParameter savedVitalParameter = vitalParameterRepository.save(vitalParameter);

        // When
        Optional<VitalParameter> foundVitalParameter = vitalParameterRepository.findById(savedVitalParameter.getId());

        // Then
        assertThat(foundVitalParameter).isPresent();
        assertThat(foundVitalParameter.get().getParameterType()).isEqualTo(ParameterType.TEMPERATURE);
    }

    /**
     * Verifies successful vital parameter update with modified parameter type.
     */
    @Test
    void testUpdateVitalParameter() {
        // Given
        VitalParameter vitalParameter = new VitalParameter(ParameterType.TEMPERATURE);
        VitalParameter savedVitalParameter = vitalParameterRepository.save(vitalParameter);

        // When - Create new vital parameter with different type and set version
        VitalParameter updatedVitalParameter = new VitalParameter(ParameterType.OXIMETRY);
        updatedVitalParameter.setId(savedVitalParameter.getId());
        updatedVitalParameter.setVersion(savedVitalParameter.getVersion()); // Set the version to avoid JPA error
        updatedVitalParameter = vitalParameterRepository.save(updatedVitalParameter);

        // Then
        assertThat(updatedVitalParameter.getParameterType()).isEqualTo(ParameterType.OXIMETRY);
    }

    /**
     * Verifies successful vital parameter deletion from database.
     */
    @Test
    void testDeleteVitalParameter() {
        // Given
        VitalParameter vitalParameter = new VitalParameter(ParameterType.TEMPERATURE);
        VitalParameter savedVitalParameter = vitalParameterRepository.save(vitalParameter);

        // When
        vitalParameterRepository.delete(savedVitalParameter);

        // Then
        Optional<VitalParameter> foundVitalParameter = vitalParameterRepository.findById(savedVitalParameter.getId());
        assertThat(foundVitalParameter).isEmpty();
    }

    /**
     * Verifies successful retrieval of vital parameter by parameter type.
     */
    @Test
    void testFindByParameterType() {
        // Given
        VitalParameter temperatureParameter = new VitalParameter(ParameterType.TEMPERATURE);
        vitalParameterRepository.save(temperatureParameter);

        VitalParameter oximetryParameter = new VitalParameter(ParameterType.OXIMETRY);
        vitalParameterRepository.save(oximetryParameter);

        // When
        VitalParameter foundTemperature = vitalParameterRepository.findByParameterType(ParameterType.TEMPERATURE);

        // Then
        assertThat(foundTemperature).isNotNull();
        assertThat(foundTemperature.getParameterType()).isEqualTo(ParameterType.TEMPERATURE);
    }

    /**
     * Verifies that findByParameterType returns null for non-existent parameter type.
     */
    @Test
    void testFindByParameterTypeNotFound() {
        // When
        VitalParameter foundParameter = vitalParameterRepository.findByParameterType(ParameterType.ECG);

        // Then
        assertThat(foundParameter).isNull();
    }

    /**
     * Verifies successful retrieval of all vital parameters.
     */
    @Test
    void testFindAll() {
        // Given
        VitalParameter temperatureParameter = new VitalParameter(ParameterType.TEMPERATURE);
        vitalParameterRepository.save(temperatureParameter);

        VitalParameter oximetryParameter = new VitalParameter(ParameterType.OXIMETRY);
        vitalParameterRepository.save(oximetryParameter);

        VitalParameter pulseParameter = new VitalParameter(ParameterType.PULSE);
        vitalParameterRepository.save(pulseParameter);

        // When
        List<VitalParameter> allParameters = vitalParameterRepository.findAll();

        // Then
        assertThat(allParameters).hasSize(3);
        assertThat(allParameters).extracting("parameterType")
                .contains(ParameterType.TEMPERATURE, ParameterType.OXIMETRY, ParameterType.PULSE);
    }

    /**
     * Verifies that findById returns empty for non-existent ID.
     */
    @Test
    void testFindByIdNotFound() {
        // When
        Optional<VitalParameter> foundParameter = vitalParameterRepository.findById(999L);

        // Then
        assertThat(foundParameter).isEmpty();
    }
} 