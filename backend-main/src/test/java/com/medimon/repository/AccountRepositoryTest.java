package com.medimon.repository;

import com.medimon.entity.Account;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests AccountRepository functionality for account data persistence operations.
 * Validates CRUD operations and custom query methods.
 */
@DataJpaTest
@Testcontainers
class AccountRepositoryTest {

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
    private AccountRepository accountRepository;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
    }

    /**
     * Verifies successful account creation with proper data persistence.
     */
    @Test
    void testCreateAccount() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("password123");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());

        // When
        Account savedAccount = accountRepository.save(account);

        // Then
        assertThat(savedAccount.getId()).isNotNull();
        assertThat(savedAccount.getUsername()).isEqualTo("testuser");
        assertThat(savedAccount.getRole()).isEqualTo("ROLE_USER");
    }

    /**
     * Verifies successful account retrieval by username.
     */
    @Test
    void testFindByUsername() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("password123");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        Optional<Account> foundAccount = accountRepository.findByUsername("testuser");

        // Then
        assertThat(foundAccount).isPresent();
        assertThat(foundAccount.get().getUsername()).isEqualTo("testuser");
    }

    /**
     * Verifies successful account update with modified data.
     */
    @Test
    void testUpdateAccount() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("password123");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        Account savedAccount = accountRepository.save(account);

        // When
        savedAccount.setPassword("newpassword456");
        savedAccount.setRole("ROLE_ADMIN");
        Account updatedAccount = accountRepository.save(savedAccount);

        // Then
        assertThat(updatedAccount.getPassword()).isEqualTo("newpassword456");
        assertThat(updatedAccount.getRole()).isEqualTo("ROLE_ADMIN");
    }

    /**
     * Verifies successful account deletion from database.
     */
    @Test
    void testDeleteAccount() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("password123");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        Account savedAccount = accountRepository.save(account);

        // When
        accountRepository.delete(savedAccount);

        // Then
        Optional<Account> foundAccount = accountRepository.findByUsername("testuser");
        assertThat(foundAccount).isEmpty();
    }

    /**
     * Verifies empty result when searching for non-existent username.
     */
    @Test
    void testFindByUsernameNotFound() {
        // When
        Optional<Account> foundAccount = accountRepository.findByUsername("nonexistent");

        // Then
        assertThat(foundAccount).isEmpty();
    }
} 