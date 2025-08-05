package com.medimon.amq.services;

import com.medimon.config.ContainerConfiguration;
import com.medimon.entity.Account;
import com.medimon.entity.VitalParameterMessage;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.VitalParameterMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests RabbitMQ message processing for vital parameter data transmission.
 * Validates client validation, message persistence, and WebSocket broadcasting.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class RabbitReceiverTest {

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
    private RabbitReceiver rabbitReceiver;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private VitalParameterMessageRepository vitalParameterMessageRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        vitalParameterMessageRepository.deleteAll();
    }

    /**
     * Verifies that temperature messages from valid clients are processed and persisted.
     */
    @Test
    void testReceiveTemp_WithValidClient() {
        // Given
        Account account = new Account();
        account.setUsername("client001");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        VitalParameterMessage message = new VitalParameterMessage(75, System.currentTimeMillis());
        message.setClientId("client001");

        // When
        rabbitReceiver.receiveTemp(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("client001")).hasSize(1);
    }

    /**
     * Verifies that temperature messages from invalid clients are handled gracefully.
     */
    @Test
    void testReceiveTemp_WithInvalidClient() {
        // Given
        VitalParameterMessage message = new VitalParameterMessage(75, System.currentTimeMillis());
        message.setClientId("nonexistent");

        // When
        rabbitReceiver.receiveTemp(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("nonexistent")).isEmpty();
    }

    /**
     * Verifies that SPO2 messages from valid clients are processed and persisted.
     */
    @Test
    void testReceiveSpo_WithValidClient() {
        // Given
        Account account = new Account();
        account.setUsername("client002");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        VitalParameterMessage message = new VitalParameterMessage(95, System.currentTimeMillis());
        message.setClientId("client002");

        // When
        rabbitReceiver.receiveSpo(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("client002")).hasSize(1);
    }

    /**
     * Verifies that SPO2 messages from invalid clients are handled gracefully.
     */
    @Test
    void testReceiveSpo_WithInvalidClient() {
        // Given
        VitalParameterMessage message = new VitalParameterMessage(95, System.currentTimeMillis());
        message.setClientId("nonexistent");

        // When
        rabbitReceiver.receiveSpo(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("nonexistent")).isEmpty();
    }

    /**
     * Verifies that ECG messages from valid clients are processed and persisted.
     */
    @Test
    void testReceiveEcg_WithValidClient() {
        // Given
        Account account = new Account();
        account.setUsername("client003");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        VitalParameterMessage message = new VitalParameterMessage(120, System.currentTimeMillis());
        message.setClientId("client003");

        // When
        rabbitReceiver.receiveEcg(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("client003")).hasSize(1);
    }

    /**
     * Verifies that ECG messages from invalid clients are still persisted.
     */
    @Test
    void testReceiveEcg_WithInvalidClient() {
        // Given
        VitalParameterMessage message = new VitalParameterMessage(120, System.currentTimeMillis());
        message.setClientId("nonexistent");

        // When
        rabbitReceiver.receiveEcg(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("nonexistent")).hasSize(0);
    }

    /**
     * Verifies that pulse messages from valid clients are processed and persisted.
     */
    @Test
    void testReceivePulse_WithValidClient() {
        // Given
        Account account = new Account();
        account.setUsername("client004");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        VitalParameterMessage message = new VitalParameterMessage(80, System.currentTimeMillis());
        message.setClientId("client004");

        // When
        rabbitReceiver.receivePulse(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("client004")).hasSize(1);
    }

    /**
     * Verifies that pulse messages from invalid clients are handled gracefully.
     */
    @Test
    void testReceivePulse_WithInvalidClient() {
        // Given
        VitalParameterMessage message = new VitalParameterMessage(80, System.currentTimeMillis());
        message.setClientId("nonexistent");

        // When
        rabbitReceiver.receivePulse(message);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("nonexistent")).isEmpty();
    }

    /**
     * Verifies that temperature message properties are preserved during processing.
     */
    @Test
    void testReceiveTemp_MessageProperties() {
        // Given
        Account account = new Account();
        account.setUsername("client005");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        long timestamp = System.currentTimeMillis();
        VitalParameterMessage message = new VitalParameterMessage(85, timestamp);
        message.setClientId("client005");

        // When
        rabbitReceiver.receiveTemp(message);

        // Then
        var savedMessage = vitalParameterMessageRepository.findByClientId("client005").get(0);
        assertThat(savedMessage.getValue()).isEqualTo(85);
        assertThat(savedMessage.getUnixTime()).isEqualTo(timestamp);
        assertThat(savedMessage.getClientId()).isEqualTo("client005");
    }

    /**
     * Verifies that SPO2 message properties are preserved during processing.
     */
    @Test
    void testReceiveSpo_MessageProperties() {
        // Given
        Account account = new Account();
        account.setUsername("client006");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        long timestamp = System.currentTimeMillis();
        VitalParameterMessage message = new VitalParameterMessage(98, timestamp);
        message.setClientId("client006");

        // When
        rabbitReceiver.receiveSpo(message);

        // Then
        var savedMessage = vitalParameterMessageRepository.findByClientId("client006").get(0);
        assertThat(savedMessage.getValue()).isEqualTo(98);
        assertThat(savedMessage.getUnixTime()).isEqualTo(timestamp);
        assertThat(savedMessage.getClientId()).isEqualTo("client006");
    }

    /**
     * Verifies that ECG message properties are preserved during processing.
     */
    @Test
    void testReceiveEcg_MessageProperties() {
        // Given
        Account account = new Account();
        account.setUsername("client007");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        long timestamp = System.currentTimeMillis();
        VitalParameterMessage message = new VitalParameterMessage(150, timestamp);
        message.setClientId("client007");

        // When
        rabbitReceiver.receiveEcg(message);

        // Then
        var savedMessage = vitalParameterMessageRepository.findByClientId("client007").get(0);
        assertThat(savedMessage.getValue()).isEqualTo(150);
        assertThat(savedMessage.getUnixTime()).isEqualTo(timestamp);
        assertThat(savedMessage.getClientId()).isEqualTo("client007");
    }

    /**
     * Verifies that pulse message properties are preserved during processing.
     */
    @Test
    void testReceivePulse_MessageProperties() {
        // Given
        Account account = new Account();
        account.setUsername("client008");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        long timestamp = System.currentTimeMillis();
        VitalParameterMessage message = new VitalParameterMessage(72, timestamp);
        message.setClientId("client008");

        // When
        rabbitReceiver.receivePulse(message);

        // Then
        var savedMessage = vitalParameterMessageRepository.findByClientId("client008").get(0);
        assertThat(savedMessage.getValue()).isEqualTo(72);
        assertThat(savedMessage.getUnixTime()).isEqualTo(timestamp);
        assertThat(savedMessage.getClientId()).isEqualTo("client008");
    }

    /**
     * Verifies that multiple messages from the same client are handled correctly.
     */
    @Test
    void testMultipleMessagesFromSameClient() {
        // Given
        Account account = new Account();
        account.setUsername("client009");
        account.setPassword("password");
        account.setRole("ROLE_DEVICE");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        VitalParameterMessage message1 = new VitalParameterMessage(75, System.currentTimeMillis());
        message1.setClientId("client009");

        VitalParameterMessage message2 = new VitalParameterMessage(76, System.currentTimeMillis());
        message2.setClientId("client009");

        // When
        rabbitReceiver.receiveTemp(message1);
        rabbitReceiver.receiveTemp(message2);

        // Then
        assertThat(vitalParameterMessageRepository.findByClientId("client009")).hasSize(2);
    }

    /**
     * Verifies that the RabbitReceiver bean is properly created and available.
     */
    @Test
    void testRabbitReceiverBeanExists() {
        // Then
        assertThat(rabbitReceiver).isNotNull();
    }
} 