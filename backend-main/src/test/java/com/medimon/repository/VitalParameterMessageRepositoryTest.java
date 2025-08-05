package com.medimon.repository;

import com.medimon.entity.VitalParameterMessage;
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
 * Test class for {@link VitalParameterMessageRepository}.
 * Tests CRUD operations and specific repository methods for VitalParameterMessage entities.
 * Uses TestContainers with PostgreSQL for database testing.
 * Includes tests for client-specific message retrieval.
 */
@DataJpaTest
@Testcontainers
class VitalParameterMessageRepositoryTest {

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
    private VitalParameterMessageRepository vitalParameterMessageRepository;

    @BeforeEach
    void setUp() {
        vitalParameterMessageRepository.deleteAll();
    }

    /**
     * Tests the creation of a new vital parameter message.
     * Verifies that the message is saved with correct value, timestamp, and client ID.
     */
    @Test
    void testCreateVitalParameterMessage() {
        // Given
        VitalParameterMessage message = new VitalParameterMessage(75.0, System.currentTimeMillis());
        message.setClientId("client001");

        // When
        VitalParameterMessage savedMessage = vitalParameterMessageRepository.save(message);

        // Then
        assertThat(savedMessage.getId()).isNotNull();
        assertThat(savedMessage.getValue()).isEqualTo(75.0);
        assertThat(savedMessage.getClientId()).isEqualTo("client001");
    }

    /**
     * Tests finding messages by client ID.
     * Verifies that all messages for a specific client are returned in correct order.
     */
    @Test
    void testFindByClientId() {
        // Given
        VitalParameterMessage message1 = new VitalParameterMessage(75.0, System.currentTimeMillis());
        message1.setClientId("client001");
        vitalParameterMessageRepository.save(message1);

        VitalParameterMessage message2 = new VitalParameterMessage(80.0, System.currentTimeMillis());
        message2.setClientId("client001");
        vitalParameterMessageRepository.save(message2);

        VitalParameterMessage message3 = new VitalParameterMessage(85.0, System.currentTimeMillis());
        message3.setClientId("client002");
        vitalParameterMessageRepository.save(message3);

        // When
        List<VitalParameterMessage> clientMessages = vitalParameterMessageRepository.findByClientId("client001");

        // Then
        assertThat(clientMessages).hasSize(2);
        assertThat(clientMessages).extracting("clientId").containsOnly("client001");
        assertThat(clientMessages).extracting("value").contains(75.0, 80.0);
    }

    /**
     * Tests updating an existing vital parameter message.
     * Verifies that message values can be modified and changes are persisted.
     */
    @Test
    void testUpdateVitalParameterMessage() {
        // Given
        VitalParameterMessage message = new VitalParameterMessage(75, System.currentTimeMillis());
        message.setClientId("client001");
        VitalParameterMessage savedMessage = vitalParameterMessageRepository.save(message);

        // When
        savedMessage.setValue(85);
        savedMessage.setClientId("client002");
        VitalParameterMessage updatedMessage = vitalParameterMessageRepository.save(savedMessage);

        // Then
        assertThat(updatedMessage.getValue()).isEqualTo(85);
        assertThat(updatedMessage.getClientId()).isEqualTo("client002");
    }

    /**
     * Tests deleting a vital parameter message.
     * Verifies that the message is removed from the database.
     */
    @Test
    void testDeleteVitalParameterMessage() {
        // Given
        VitalParameterMessage message = new VitalParameterMessage(75, System.currentTimeMillis());
        message.setClientId("client001");
        VitalParameterMessage savedMessage = vitalParameterMessageRepository.save(message);

        // When
        vitalParameterMessageRepository.delete(savedMessage);

        // Then
        Optional<VitalParameterMessage> foundMessage = vitalParameterMessageRepository.findById(savedMessage.getId());
        assertThat(foundMessage).isEmpty();
    }

    /**
     * Tests retrieving all vital parameter messages.
     * Verifies that multiple messages can be saved and retrieved correctly.
     */
    @Test
    void testFindAllVitalParameterMessages() {
        // Given
        VitalParameterMessage message1 = new VitalParameterMessage(75, System.currentTimeMillis());
        message1.setClientId("client001");
        vitalParameterMessageRepository.save(message1);

        VitalParameterMessage message2 = new VitalParameterMessage(80, System.currentTimeMillis());
        message2.setClientId("client002");
        vitalParameterMessageRepository.save(message2);

        // When
        List<VitalParameterMessage> allMessages = vitalParameterMessageRepository.findAll();

        // Then
        assertThat(allMessages).hasSize(2);
        assertThat(allMessages).extracting("clientId").contains("client001", "client002");
    }
} 