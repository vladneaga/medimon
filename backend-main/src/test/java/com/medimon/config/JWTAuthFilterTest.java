package com.medimon.config;

import com.medimon.entity.Account;
import com.medimon.entity.User;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import com.medimon.service.AccountDetailsService;
import com.medimon.service.JWTUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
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
 * Tests JWT authentication filter functionality for HTTP request processing.
 * Validates token extraction, user authentication, and security context management.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class JWTAuthFilterTest {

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
    private JWTAuthFilter jwtAuthFilter;

    @Autowired
    private JWTUtils jwtUtils;

    @Autowired
    private AccountDetailsService accountDetailsService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        userRepository.deleteAll();

        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();

        // Clear security context
        SecurityContextHolder.clearContext();
    }

    /**
     * Verifies successful JWT authentication with a valid token.
     */
    @Test
    void testDoFilterInternal_WithValidToken() throws Exception {
        // Given
        String username = "testuser";
        String password = "testPassword123";

        // Create test user
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        // Generate valid token
        String validToken = jwtUtils.generateToken(accountDetailsService.loadUserByUsername(username));
        request.addHeader("Authorization", "Bearer " + validToken);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo(username);
    }

    /**
     * Verifies filter behavior when no Authorization header is present.
     */
    @Test
    void testDoFilterInternal_NoAuthorizationHeader() throws Exception {
        // Given - No Authorization header

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    /**
     * Verifies filter behavior with an empty Authorization header.
     */
    @Test
    void testDoFilterInternal_EmptyAuthorizationHeader() throws Exception {
        // Given
        request.addHeader("Authorization", "");

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    /**
     * Verifies filter behavior with a blank Authorization header.
     */
    @Test
    void testDoFilterInternal_BlankAuthorizationHeader() throws Exception {
        // Given
        request.addHeader("Authorization", "   ");

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    /**
     * Verifies filter behavior with an invalid token format.
     */
    @Test
    void testDoFilterInternal_InvalidTokenFormat() throws Exception {
        // Given
        request.addHeader("Authorization", "InvalidFormat token");

        // When/Then - Should throw exception due to malformed JWT
        assertThatThrownBy(() -> jwtAuthFilter.doFilterInternal(request, response, filterChain))
                .isInstanceOf(Exception.class);
    }

    /**
     * Verifies filter behavior when JWT token extraction returns null.
     */
    @Test
    void testDoFilterInternal_ExtractUsernameReturnsNull() throws Exception {
        // Given
        String invalidToken = "invalid.jwt.token";
        request.addHeader("Authorization", "Bearer " + invalidToken);

        // When/Then - Should throw exception due to malformed JWT
        assertThatThrownBy(() -> jwtAuthFilter.doFilterInternal(request, response, filterChain))
                .isInstanceOf(Exception.class);
    }

    /**
     * Verifies filter behavior when the user specified in the JWT token doesn't exist.
     */
    @Test
    void testDoFilterInternal_UserNotFound() throws Exception {
        // Given
        // Create a valid user first to generate a token
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        account.setUser(user);
        account = accountRepository.save(account);

        // Generate valid token but then delete the user to simulate "user not found"
        String validToken = jwtUtils.generateToken(accountDetailsService.loadUserByUsername("testuser"));
        accountRepository.delete(account);
        userRepository.delete(user);

        request.addHeader("Authorization", "Bearer " + validToken);

        // When/Then - Should throw exception due to user not found
        assertThatThrownBy(() -> jwtAuthFilter.doFilterInternal(request, response, filterChain))
                .isInstanceOf(Exception.class);
    }

    /**
     * Verifies filter behavior with an invalid JWT token.
     */
    @Test
    void testDoFilterInternal_TokenNotValid() throws Exception {
        // Given
        String invalidToken = "invalid.jwt.token";
        request.addHeader("Authorization", "Bearer " + invalidToken);

        // When/Then - Should throw exception due to malformed JWT
        assertThatThrownBy(() -> jwtAuthFilter.doFilterInternal(request, response, filterChain))
                .isInstanceOf(Exception.class);
    }

    /**
     * Verifies filter behavior when a user is already authenticated.
     */
    @Test
    void testDoFilterInternal_AlreadyAuthenticated() throws Exception {
        // Given
        String username = "testuser";
        String password = "testPassword123";

        // Create test user
        User user = new User();
        user.setFirstname("Test");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword("encodedPassword");
        account.setRole("ROLE_USER");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        // Set up existing authentication
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        "existinguser", null, null));

        // Generate valid token
        String validToken = jwtUtils.generateToken(accountDetailsService.loadUserByUsername(username));
        request.addHeader("Authorization", "Bearer " + validToken);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        // Should not change existing authentication
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("existinguser");
    }

    /**
     * Verifies filter behavior with a different token prefix.
     */
    @Test
    void testDoFilterInternal_WithDifferentTokenPrefix() throws Exception {
        // Given
        request.addHeader("Authorization", "Token valid.jwt.token");

        // When/Then - Should throw exception due to malformed JWT
        assertThatThrownBy(() -> jwtAuthFilter.doFilterInternal(request, response, filterChain))
                .isInstanceOf(Exception.class);
    }

    /**
     * Verifies filter behavior with a null Authorization header.
     */
    @Test
    void testDoFilterInternal_WithNullAuthorizationHeader() throws Exception {
        // Given - No Authorization header set (null by default)

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    /**
     * Verifies filter behavior with a very short token.
     */
    @Test
    void testDoFilterInternal_WithVeryShortToken() throws Exception {
        // Given
        request.addHeader("Authorization", "Bearer a");

        // When/Then - Should throw exception due to malformed JWT
        assertThatThrownBy(() -> jwtAuthFilter.doFilterInternal(request, response, filterChain))
                .isInstanceOf(Exception.class);
    }

    /**
     * Verifies successful JWT authentication with an admin role.
     */
    @Test
    void testDoFilterInternal_WithAdminRole() throws Exception {
        // Given
        String username = "adminuser";
        String password = "adminPassword123";

        // Create admin user
        User user = new User();
        user.setFirstname("Admin");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword("encodedPassword");
        account.setRole("ROLE_ADMIN");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        // Generate valid token
        String validToken = jwtUtils.generateToken(accountDetailsService.loadUserByUsername(username));
        request.addHeader("Authorization", "Bearer " + validToken);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo(username);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Verifies successful JWT authentication with a physician role.
     */
    @Test
    void testDoFilterInternal_WithPhysicianRole() throws Exception {
        // Given
        String username = "physicianuser";
        String password = "physicianPassword123";

        // Create physician user
        User user = new User();
        user.setFirstname("Physician");
        user.setLastname("User");
        user.setDateOfBirth(new Date());
        user = userRepository.save(user);

        // Create account without user first
        Account account = new Account();
        account.setUsername(username);
        account.setPassword("encodedPassword");
        account.setRole("ROLE_PHYSICIAN");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        // Generate valid token
        String validToken = jwtUtils.generateToken(accountDetailsService.loadUserByUsername(username));
        request.addHeader("Authorization", "Bearer " + validToken);

        // When
        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        // Then
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo(username);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PHYSICIAN"));
    }
} 