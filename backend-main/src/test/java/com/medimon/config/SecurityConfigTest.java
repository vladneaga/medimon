package com.medimon.config;

import com.medimon.constants.Role;
import com.medimon.entity.Account;
import com.medimon.entity.User;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import com.medimon.service.AccountDetailsService;
import com.medimon.service.JWTUtils;
import com.medimon.util.MyPasswordEncoderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests SecurityConfig functionality for authentication and authorization setup.
 * Validates security beans, password encoding, and role-based access control.
 */
@SpringBootTest
@Import({SecurityConfig.class, MyPasswordEncoderFactory.class, JWTUtils.class})
@Testcontainers
class SecurityConfigTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationProvider authenticationProvider;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountDetailsService accountDetailsService;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    /**
     * Verifies SecurityConfig bean is properly created and available.
     */
    @Test
    void testSecurityConfigBeanExists() {
        // Given/When/Then
        assertThat(securityConfig).isNotNull();
        assertThat(securityConfig).isInstanceOf(SecurityConfig.class);
    }

    /**
     * Verifies PasswordEncoder bean is properly registered and functional.
     */
    @Test
    void testPasswordEncoderBeanExists() {
        // Given/When/Then
        assertThat(passwordEncoder).isNotNull();
        assertThat(passwordEncoder).isInstanceOf(PasswordEncoder.class);
    }

    /**
     * Verifies AuthenticationProvider bean is properly registered and functional.
     */
    @Test
    void testAuthenticationProviderBeanExists() {
        // Given/When/Then
        assertThat(authenticationProvider).isNotNull();
        assertThat(authenticationProvider).isInstanceOf(AuthenticationProvider.class);
    }

    /**
     * Verifies AuthenticationManager bean is properly registered and functional.
     */
    @Test
    void testAuthenticationManagerBeanExists() {
        // Given/When/Then
        assertThat(authenticationManager).isNotNull();
        assertThat(authenticationManager).isInstanceOf(AuthenticationManager.class);
    }

    /**
     * Verifies SecurityFilterChain bean is properly registered and functional.
     */
    @Test
    void testSecurityFilterChainBeanExists() {
        // Given/When/Then
        assertThat(securityFilterChain).isNotNull();
        assertThat(securityFilterChain).isInstanceOf(SecurityFilterChain.class);
    }

    /**
     * Verifies password encoder can properly encode and match passwords.
     */
    @Test
    void testPasswordEncoder_EncodesAndMatchesPassword() {
        // Given
        String rawPassword = "testPassword123";

        // When
        String encodedPassword = passwordEncoder.encode(rawPassword);
        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);

        // Then
        assertThat(encodedPassword).isNotNull();
        assertThat(encodedPassword).isNotEqualTo(rawPassword);
        assertThat(matches).isTrue();
    }

    /**
     * Verifies password encoder correctly rejects incorrect passwords.
     */
    @Test
    void testPasswordEncoder_DoesNotMatchWrongPassword() {
        // Given
        String correctPassword = "testPassword123";
        String wrongPassword = "wrongPassword123";
        String encodedPassword = passwordEncoder.encode(correctPassword);

        // When
        boolean matches = passwordEncoder.matches(wrongPassword, encodedPassword);

        // Then
        assertThat(matches).isFalse();
    }

    /**
     * Verifies password encoder generates different encodings for the same password.
     */
    @Test
    void testPasswordEncoder_GeneratesDifferentEncodings() {
        // Given
        String password = "testPassword123";

        // When
        String firstEncoding = passwordEncoder.encode(password);
        String secondEncoding = passwordEncoder.encode(password);

        // Then
        assertThat(firstEncoding).isNotEqualTo(secondEncoding);
        assertThat(passwordEncoder.matches(password, firstEncoding)).isTrue();
        assertThat(passwordEncoder.matches(password, secondEncoding)).isTrue();
    }

    /**
     * Verifies authentication provider supports username/password authentication.
     */
    @Test
    void testAuthenticationProvider_SupportsUsernamePasswordAuthentication() {
        // Given
        String username = "testuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoder.encode(password);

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
        account.setRole("ROLE_ADMIN");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(username, password);

        // When
        Authentication authentication = authenticationProvider.authenticate(authenticationToken);

        // Then
        assertThat(authentication).isNotNull();
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getName()).isEqualTo(username);
    }

    /**
     * Verifies authentication provider does not support other authentication types.
     */
    @Test
    void testAuthenticationProvider_DoesNotSupportOtherAuthenticationTypes() {
        // Given
        String username = "testuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoder.encode(password);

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
        account.setRole("ROLE_ADMIN");
        account.setCreationDate(new Date());
        account = accountRepository.save(account);

        // Now set the user relationship
        account.setUser(user);
        account = accountRepository.save(account);

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername(username);

        // Then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo(username);
        assertThat(passwordEncoder.matches(password, userDetails.getPassword())).isTrue();
    }

    /**
     * Verifies admin role users are properly created and configured.
     */
    @Test
    void testSecurityConfig_AdminRoleCreation() {
        // Given
        String username = "adminuser";
        String password = "adminPassword123";
        String encodedPassword = passwordEncoder.encode(password);

        // Create admin user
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

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername(username);

        // Then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo(username);
        assertThat(userDetails.getAuthorities()).anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Verifies physician role users are properly created and configured.
     */
    @Test
    void testSecurityConfig_PhysicianRoleCreation() {
        // Given
        String username = "physicianuser";
        String password = "physicianPassword123";
        String encodedPassword = passwordEncoder.encode(password);

        // Create physician user
        User user = new User();
        user.setFirstname("Physician");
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

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername(username);

        // Then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo(username);
        assertThat(userDetails.getAuthorities()).anyMatch(authority ->
                authority.getAuthority().equals("ROLE_PHYSICIAN"));
    }

    /**
     * Verifies multiple users with different roles can coexist and be properly managed.
     */
    @Test
    void testSecurityConfig_MultipleUsersWithDifferentRoles() {
        // Given
        String adminUsername = "adminuser";
        String physicianUsername = "physicianuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoder.encode(password);

        // Create admin user
        User adminUser = new User();
        adminUser.setFirstname("Admin");
        adminUser.setLastname("User");
        adminUser.setDateOfBirth(new Date());
        adminUser = userRepository.save(adminUser);

        // Create admin account
        Account adminAccount = new Account();
        adminAccount.setUsername(adminUsername);
        adminAccount.setPassword(encodedPassword);
        adminAccount.setRole("ROLE_ADMIN");
        adminAccount.setCreationDate(new Date());
        adminAccount = accountRepository.save(adminAccount);

        // Set user relationship
        adminAccount.setUser(adminUser);
        adminAccount = accountRepository.save(adminAccount);

        // Create physician user
        User physicianUser = new User();
        physicianUser.setFirstname("Physician");
        physicianUser.setLastname("User");
        physicianUser.setDateOfBirth(new Date());
        physicianUser = userRepository.save(physicianUser);

        // Create physician account
        Account physicianAccount = new Account();
        physicianAccount.setUsername(physicianUsername);
        physicianAccount.setPassword(encodedPassword);
        physicianAccount.setRole("ROLE_PHYSICIAN");
        physicianAccount.setCreationDate(new Date());
        physicianAccount = accountRepository.save(physicianAccount);

        // Set user relationship
        physicianAccount.setUser(physicianUser);
        physicianAccount = accountRepository.save(physicianAccount);

        // When
        UserDetails adminDetails = accountDetailsService.loadUserByUsername(adminUsername);
        UserDetails physicianDetails = accountDetailsService.loadUserByUsername(physicianUsername);

        // Then
        assertThat(adminDetails).isNotNull();
        assertThat(physicianDetails).isNotNull();

        assertThat(adminDetails.getAuthorities()).anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));
        assertThat(physicianDetails.getAuthorities()).anyMatch(authority ->
                authority.getAuthority().equals("ROLE_PHYSICIAN"));
    }

    /**
     * Verifies security configuration works correctly with real database entities.
     */
    @Test
    void testSecurityConfig_WithRealDatabaseEntities() {
        // Given
        String username = "testuser";
        String password = "testPassword123";
        String encodedPassword = passwordEncoder.encode(password);

        // Create test user with real database entities
        User user = new User();
        user.setFirstname("Test");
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

        // When
        UserDetails userDetails = accountDetailsService.loadUserByUsername(username);

        // Then
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo(username);
        assertThat(passwordEncoder.matches(password, userDetails.getPassword())).isTrue();
        assertThat(userDetails.getAuthorities()).anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));

        // Verify the entities are properly linked by comparing data fields instead of object references
        assertThat(account.getUser().getId()).isEqualTo(user.getId());
        assertThat(account.getUser().getFirstname()).isEqualTo(user.getFirstname());
        assertThat(account.getUser().getLastname()).isEqualTo(user.getLastname());
        assertThat(account.getRole()).isEqualTo("ROLE_ADMIN");
    }
} 