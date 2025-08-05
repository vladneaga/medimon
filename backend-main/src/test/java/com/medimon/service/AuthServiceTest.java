package com.medimon.service;

import com.medimon.config.ContainerConfiguration;
import com.medimon.dto.request.CreateAdminRequestDto;
import com.medimon.dto.request.SignInRequestDto;
import com.medimon.entity.Account;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import com.medimon.security.AuthProviderImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.BadCredentialsException;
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
 * Test class for {@link AuthService}.
 * Tests authentication operations and user sign-in functionality.
 * Validates JWT token generation, credential verification, and default admin setup.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful authentication scenarios and error handling for invalid credentials.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class AuthServiceTest {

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
    private AuthService authService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminService adminService;

    /**
     * Sets up the test environment before each test method.
     * Cleans the database to ensure isolated test execution.
     */
    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    /**
     * Verifies successful user sign-in with valid credentials.
     * Tests that a user with correct username and password can sign in
     * and receive a valid JWT token for authentication.
     */
    @Test
    void testSignIn_Success() {
        // Given
        CreateAdminRequestDto adminRequest = new CreateAdminRequestDto();
        adminRequest.setUsername("testuser");
        adminRequest.setPassword("password123");
        adminRequest.setFirstname("John");
        adminRequest.setLastname("Doe");
        adminRequest.setDateOfBirth(new Date());
        adminService.registerAdmin(adminRequest);

        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("testuser");
        signInRequest.setPassword("password123");

        // When
        String token = authService.signIn(signInRequest);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    /**
     * Verifies that sign-in fails with invalid credentials.
     * Tests that attempting to sign in with incorrect password
     * throws a BadCredentialsException.
     */
    @Test
    void testSignIn_InvalidCredentials() {
        // Given
        CreateAdminRequestDto adminRequest = new CreateAdminRequestDto();
        adminRequest.setUsername("testuser");
        adminRequest.setPassword("password123");
        adminRequest.setFirstname("John");
        adminRequest.setLastname("Doe");
        adminRequest.setDateOfBirth(new Date());
        adminService.registerAdmin(adminRequest);

        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("testuser");
        signInRequest.setPassword("wrongpassword");

        // When/Then
        assertThatThrownBy(() -> authService.signIn(signInRequest))
                .isInstanceOf(BadCredentialsException.class);
    }

    /**
     * Verifies that sign-in fails when user does not exist.
     * Tests that attempting to sign in with a non-existent username
     * throws a UsernameNotFoundException.
     */
    @Test
    void testSignIn_UserNotFound() {
        // Given
        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("nonexistent");
        signInRequest.setPassword("password123");

        // When/Then
        assertThatThrownBy(() -> authService.signIn(signInRequest))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    /**
     * Verifies that default admin account is created during setup.
     * Tests that the setup method creates a default admin account
     * with predefined credentials when no admin exists.
     */
    @Test
    void testSetup_CreatesDefaultAdmin() {
        // Given - No admin exists initially
        assertThat(accountRepository.findByUsername("admin")).isEmpty();

        // When
        authService.setup();

        // Then
        assertThat(accountRepository.findByUsername("admin")).isPresent();
        Account adminAccount = accountRepository.findByUsername("admin").get();
        assertThat(adminAccount.getRole()).isEqualTo("ROLE_ADMIN");
        assertThat(adminAccount.getUser()).isNotNull();
        assertThat(adminAccount.getUser().getFirstname()).isEqualTo("admin");
        assertThat(adminAccount.getUser().getLastname()).isEqualTo("admin1");
    }

    /**
     * Verifies that setup does not create duplicate admin accounts.
     * Tests that calling setup multiple times does not create
     * duplicate admin accounts in the database.
     */
    @Test
    void testSetup_DoesNotCreateDuplicateAdmin() {
        // Given - Admin already exists
        authService.setup();
        assertThat(accountRepository.findByUsername("admin")).isPresent();
        long initialCount = accountRepository.count();

        // When
        authService.setup();

        // Then - No duplicate should be created
        assertThat(accountRepository.count()).isEqualTo(initialCount);
        assertThat(accountRepository.findByUsername("admin")).isPresent();
    }

    /**
     * Verifies successful sign-in with default admin credentials.
     * Tests that the default admin account created during setup
     * can be used for authentication with the predefined credentials.
     */
    @Test
    void testSignIn_WithDefaultAdmin() {
        // Given
        authService.setup();

        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("admin");
        signInRequest.setPassword("admin1");

        // When
        String token = authService.signIn(signInRequest);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    /**
     * Verifies that sign-in fails with empty username.
     * Tests that attempting to sign in with an empty username
     * throws a UsernameNotFoundException.
     */
    @Test
    void testSignIn_EmptyUsername() {
        // Given
        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("");
        signInRequest.setPassword("password123");

        // When/Then
        assertThatThrownBy(() -> authService.signIn(signInRequest))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    /**
     * Verifies that sign-in fails with empty password.
     * Tests that attempting to sign in with an empty password
     * throws a BadCredentialsException.
     */
    @Test
    void testSignIn_EmptyPassword() {
        // Given
        CreateAdminRequestDto adminRequest = new CreateAdminRequestDto();
        adminRequest.setUsername("testuser");
        adminRequest.setPassword("password123");
        adminRequest.setFirstname("John");
        adminRequest.setLastname("Doe");
        adminRequest.setDateOfBirth(new Date());
        adminService.registerAdmin(adminRequest);

        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("testuser");
        signInRequest.setPassword("");

        // When/Then
        assertThatThrownBy(() -> authService.signIn(signInRequest))
                .isInstanceOf(BadCredentialsException.class);
    }

    /**
     * Verifies that sign-in fails with null username.
     * Tests that attempting to sign in with a null username
     * throws a UsernameNotFoundException.
     */
    @Test
    void testSignIn_NullUsername() {
        // Given
        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername(null);
        signInRequest.setPassword("password123");

        // When/Then
        assertThatThrownBy(() -> authService.signIn(signInRequest))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    /**
     * Verifies that sign-in fails with null password.
     * Tests that attempting to sign in with a null password
     * throws a NullPointerException during password verification.
     */
    @Test
    void testSignIn_NullPassword() {
        // Given
        CreateAdminRequestDto adminRequest = new CreateAdminRequestDto();
        adminRequest.setUsername("testuser");
        adminRequest.setPassword("password123");
        adminRequest.setFirstname("John");
        adminRequest.setLastname("Doe");
        adminRequest.setDateOfBirth(new Date());
        adminService.registerAdmin(adminRequest);

        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("testuser");
        signInRequest.setPassword(null);

        // When/Then
        assertThatThrownBy(() -> authService.signIn(signInRequest))
                .isInstanceOf(NullPointerException.class);
    }

    /**
     * Verifies that default admin password is properly encoded.
     * Tests that the default admin account created during setup
     * has an encoded password rather than plain text.
     */
    @Test
    void testSetup_DefaultAdminPasswordEncoded() {
        // Given
        authService.setup();

        // When
        Account adminAccount = accountRepository.findByUsername("admin").get();

        // Then
        assertThat(adminAccount.getPassword()).isNotEqualTo("admin1"); // Should be encoded
        assertThat(adminAccount.getPassword()).isNotEmpty();
    }

    /**
     * Verifies that generated JWT tokens have correct format.
     * Tests that the authentication service generates valid JWT tokens
     * with the proper three-part structure (header.payload.signature).
     */
    @Test
    void testSignIn_TokenFormat() {
        // Given
        CreateAdminRequestDto adminRequest = new CreateAdminRequestDto();
        adminRequest.setUsername("testuser");
        adminRequest.setPassword("password123");
        adminRequest.setFirstname("John");
        adminRequest.setLastname("Doe");
        adminRequest.setDateOfBirth(new Date());
        adminService.registerAdmin(adminRequest);

        SignInRequestDto signInRequest = new SignInRequestDto();
        signInRequest.setUsername("testuser");
        signInRequest.setPassword("password123");

        // When
        String token = authService.signIn(signInRequest);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).contains("."); // JWT tokens contain dots
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts
    }
} 