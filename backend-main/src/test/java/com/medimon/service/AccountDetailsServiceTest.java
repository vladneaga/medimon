package com.medimon.service;

import com.medimon.config.ContainerConfiguration;
import com.medimon.entity.Account;
import com.medimon.entity.AccountDetails;
import com.medimon.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test class for {@link AccountDetailsService}.
 * Tests user details loading and authentication functionality for Spring Security integration.
 * Validates user account retrieval, role-based authority assignment, and account status verification.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful authentication scenarios and error handling for invalid credentials.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class AccountDetailsServiceTest {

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
    private AccountDetailsService accountDetailsService;

    @Autowired
    private AccountRepository accountRepository;

    /**
     * Sets up the test environment before each test method.
     * Cleans the database to ensure isolated test execution.
     */
    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
    }

    /**
     * Verifies successful user details loading by username.
     * Tests that a valid user account can be retrieved and converted to UserDetails
     * with proper username, password, and role-based authorities.
     */
    @Test
    void testLoadUserByUsername_Success() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername("testuser");

        // Then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails).isInstanceOf(AccountDetails.class);
        assertThat(userDetails.getUsername()).isEqualTo("testuser");
        assertThat(userDetails.getPassword()).isEqualTo("encodedPassword");
        assertThat(userDetails.getAuthorities()).hasSize(1);
        assertThat(userDetails.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_USER");
    }

    /**
     * Verifies that non-existent users are handled with appropriate exceptions.
     * Tests that attempting to load a user that doesn't exist in the database
     * throws a UsernameNotFoundException with a descriptive error message.
     */
    @Test
    void testLoadUserByUsername_UserNotFound() {
        // When/Then
        assertThatThrownBy(() -> accountDetailsService.loadUserByUsername("nonexistent"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found!");
    }

    /**
     * Verifies that empty usernames are handled with appropriate exceptions.
     * Tests that attempting to load a user with an empty username
     * throws a UsernameNotFoundException with a descriptive error message.
     */
    @Test
    void testLoadUserByUsername_EmptyUsername() {
        // When/Then
        assertThatThrownBy(() -> accountDetailsService.loadUserByUsername(""))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found!");
    }

    /**
     * Verifies that null usernames are handled with appropriate exceptions.
     * Tests that attempting to load a user with a null username
     * throws a UsernameNotFoundException with a descriptive error message.
     */
    @Test
    void testLoadUserByUsername_NullUsername() {
        // When/Then
        assertThatThrownBy(() -> accountDetailsService.loadUserByUsername(null))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found!");
    }

    /**
     * Verifies successful loading of admin user with proper role assignment.
     * Tests that an admin account is loaded with the correct ROLE_ADMIN authority
     * and all user details are properly populated.
     */
    @Test
    void testLoadUserByUsername_AdminRole() {
        // Given
        Account account = new Account();
        account.setUsername("admin");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_ADMIN");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername("admin");

        // Then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getAuthorities()).hasSize(1);
        assertThat(userDetails.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_ADMIN");
    }

    /**
     * Verifies successful loading of physician user with proper role assignment.
     * Tests that a physician account is loaded with the correct ROLE_PHYSICIAN authority
     * and all user details are properly populated.
     */
    @Test
    void testLoadUserByUsername_PhysicianRole() {
        // Given
        Account account = new Account();
        account.setUsername("doctor");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_PHYSICIAN");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername("doctor");

        // Then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getAuthorities()).hasSize(1);
        assertThat(userDetails.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_PHYSICIAN");
    }

    /**
     * Verifies that user accounts are marked as non-expired by default.
     * Tests that the AccountDetails implementation correctly indicates
     * that user accounts do not expire.
     */
    @Test
    void testUserDetails_AccountNonExpired() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername("testuser");

        // Then
        assertThat(userDetails.isAccountNonExpired()).isTrue();
    }

    /**
     * Verifies that user accounts are marked as non-locked by default.
     * Tests that the AccountDetails implementation correctly indicates
     * that user accounts are not locked.
     */
    @Test
    void testUserDetails_AccountNonLocked() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername("testuser");

        // Then
        assertThat(userDetails.isAccountNonLocked()).isTrue();
    }

    /**
     * Verifies that user credentials are marked as non-expired by default.
     * Tests that the AccountDetails implementation correctly indicates
     * that user credentials do not expire.
     */
    @Test
    void testUserDetails_CredentialsNonExpired() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername("testuser");

        // Then
        assertThat(userDetails.isCredentialsNonExpired()).isTrue();
    }

    /**
     * Verifies that user accounts are marked as enabled by default.
     * Tests that the AccountDetails implementation correctly indicates
     * that user accounts are enabled and active.
     */
    @Test
    void testUserDetails_Enabled() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername("testuser");

        // Then
        assertThat(userDetails.isEnabled()).isTrue();
    }

    /**
     * Verifies that AccountDetails provides access to the underlying Account entity.
     * Tests that the getAccount() method returns the correct Account object
     * with all properties matching the original saved account.
     */
    @Test
    void testAccountDetails_GetAccount() {
        // Given
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        accountRepository.save(account);

        // When
        AccountDetails accountDetails = (AccountDetails) accountDetailsService.loadUserByUsername("testuser");

        // Then
        Account loadedAccount = accountDetails.getAccount();
        assertThat(loadedAccount.getId()).isEqualTo(account.getId());
        assertThat(loadedAccount.getUsername()).isEqualTo(account.getUsername());
        assertThat(loadedAccount.getPassword()).isEqualTo(account.getPassword());
        assertThat(loadedAccount.getRole()).isEqualTo(account.getRole());
        assertThat(loadedAccount.getCreationDate().getTime()).isEqualTo(account.getCreationDate().getTime());
    }
} 