package com.medimon.security;

import com.medimon.config.ContainerConfiguration;
import com.medimon.entity.Account;
import com.medimon.entity.User;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import com.medimon.service.AccountDetailsService;
import com.medimon.util.MyPasswordEncoderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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
 * Test class for {@link AuthProviderImpl}.
 * Tests custom authentication provider implementation for Spring Security.
 * Validates authentication logic, credential verification, and user details integration.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful authentication scenarios and error handling for invalid credentials.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class AuthProviderImplTest {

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
    private AuthProviderImpl authProvider;

    @Autowired
    private AccountDetailsService accountDetailsService;

    @Autowired
    private MyPasswordEncoderFactory passwordEncoderFactory;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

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
     * Verifies successful authentication with valid credentials.
     * Tests that a user with correct username and password can be authenticated
     * and receives a valid authentication token with proper authorities.
     */
    @Test
    void testAuthenticate_Success() {
        // Given
        String username = "testuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoderFactory.getInstance().encode(password);

        // Create test user
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(encodedPassword);
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, password);

        // When
        Authentication result = authProvider.authenticate(authentication);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isAuthenticated()).isTrue();
        assertThat(result.getName()).isEqualTo(username);
    }

    /**
     * Verifies that authentication fails with invalid credentials.
     * Tests that attempting to authenticate with incorrect password
     * throws a BadCredentialsException.
     */
    @Test
    void testAuthenticate_WrongPassword() {
        // Given
        String username = "testuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoderFactory.getInstance().encode(password);

        // Create test user
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(encodedPassword);
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, "wrongpassword");

        // When/Then
        assertThatThrownBy(() -> authProvider.authenticate(authentication))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Incorrect password");
    }

    /**
     * Verifies that authentication fails when user does not exist.
     * Tests that attempting to authenticate with a non-existent username
     * throws a UsernameNotFoundException.
     */
    @Test
    void testAuthenticate_UserNotFound() {
        // Given
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("nonexistent", "password");

        // When/Then
        assertThatThrownBy(() -> authProvider.authenticate(authentication))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    /**
     * Verifies that authentication fails with null username.
     * Tests that attempting to authenticate with a null username
     * throws a UsernameNotFoundException.
     */
    @Test
    void testAuthenticate_NullUsername() {
        // Given
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(null, "password");

        // When/Then
        assertThatThrownBy(() -> authProvider.authenticate(authentication))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    /**
     * Verifies that authentication fails with empty username.
     * Tests that attempting to authenticate with an empty username
     * throws a UsernameNotFoundException.
     */
    @Test
    void testAuthenticate_EmptyUsername() {
        // Given
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("", "password");

        // When/Then
        assertThatThrownBy(() -> authProvider.authenticate(authentication))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    /**
     * Verifies successful authentication with admin role.
     * Tests that an admin user can be authenticated and receives
     * the correct ROLE_ADMIN authority.
     */
    @Test
    void testAuthenticate_AdminRole() {
        // Given
        String username = "admin";
        String password = "testPassword123";
        String encodedPassword = passwordEncoderFactory.getInstance().encode(password);

        // Create test user
        User user = new User();
        user.setFirstname("Admin");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(encodedPassword);
        account.setRole("ROLE_ADMIN");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, password);

        // When
        Authentication result = authProvider.authenticate(authentication);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isAuthenticated()).isTrue();
        assertThat(result.getAuthorities()).anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Verifies successful authentication with physician role.
     * Tests that a physician user can be authenticated and receives
     * the correct ROLE_PHYSICIAN authority.
     */
    @Test
    void testAuthenticate_PhysicianRole() {
        // Given
        String username = "doctor";
        String password = "testPassword123";
        String encodedPassword = passwordEncoderFactory.getInstance().encode(password);

        // Create test user
        User user = new User();
        user.setFirstname("Doctor");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(encodedPassword);
        account.setRole("ROLE_PHYSICIAN");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, password);

        // When
        Authentication result = authProvider.authenticate(authentication);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.isAuthenticated()).isTrue();
        assertThat(result.getAuthorities()).anyMatch(authority ->
                authority.getAuthority().equals("ROLE_PHYSICIAN"));
    }

    /**
     * Verifies that authentication fails with empty password.
     * Tests that attempting to authenticate with an empty password
     * throws a BadCredentialsException.
     */
    @Test
    void testAuthenticate_EmptyPassword() {
        // Given
        String username = "testuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoderFactory.getInstance().encode(password);

        // Create test user
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(encodedPassword);
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, "");

        // When/Then
        assertThatThrownBy(() -> authProvider.authenticate(authentication))
                .isInstanceOf(BadCredentialsException.class);
    }

    /**
     * Verifies that authentication token has correct name.
     * Tests that the authenticated token contains the correct username
     * as the name in the authentication object.
     */
    @Test
    void testAuthenticate_CorrectName() {
        // Given
        String username = "testuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoderFactory.getInstance().encode(password);

        // Create test user
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(encodedPassword);
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(username, password);

        // When
        Authentication result = authProvider.authenticate(authentication);

        // Then
        assertThat(result.getName()).isEqualTo(username);
    }

    /**
     * Verifies that authentication provider supports UsernamePasswordAuthenticationToken.
     * Tests that the AuthProviderImpl correctly identifies and supports
     * the standard username/password authentication token type.
     */
    @Test
    void testSupports_UsernamePasswordAuthenticationToken() {
        // When
        boolean supports = authProvider.supports(UsernamePasswordAuthenticationToken.class);

        // Then
        assertThat(supports).isTrue();
    }

    /**
     * Verifies that authentication provider does not support other authentication types.
     * Tests that the AuthProviderImpl correctly rejects unsupported
     * authentication token types.
     */
    @Test
    void testSupports_OtherAuthenticationType() {
        // When
        boolean supports = authProvider.supports(String.class);

        // Then
        assertThat(supports).isFalse();
    }
} 