package com.medimon.service;

import com.medimon.config.ContainerConfiguration;
import com.medimon.dto.request.CreateAdminRequestDto;
import com.medimon.entity.Account;
import com.medimon.entity.User;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import com.medimon.util.MyPasswordEncoderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.EnabledIfDockerAvailable;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link AdminService}.
 * Tests admin management operations and user registration functionality.
 * Validates admin account creation, duplicate username handling, and bidirectional relationships.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful operations and error handling for invalid input scenarios.
 */
@SpringBootTest
@Import({ContainerConfiguration.class, AdminService.class, MyPasswordEncoderFactory.class})
@EnabledIfDockerAvailable
@Testcontainers
class AdminServiceTest {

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
    private AdminService adminService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MyPasswordEncoderFactory passwordEncoderFactory;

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
     * Verifies successful admin registration with valid input data.
     * Tests that an admin account can be created with proper username, password,
     * personal information, and role assignment.
     */
    @Test
    void testRegisterAdmin_Success() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("admin1");
        request.setPassword("password123");
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("admin1");
        assertThat(result.getRole()).isEqualTo("ROLE_ADMIN");
        assertThat(result.getUser().getFirstname()).isEqualTo("John");
        assertThat(result.getUser().getLastname()).isEqualTo("Doe");
    }

    /**
     * Verifies that admin registration fails when username is null.
     * Tests that the service returns null when required username field is missing.
     */
    @Test
    void testRegisterAdmin_NullUsername() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername(null);
        request.setPassword("password123");
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that admin registration fails when password is null.
     * Tests that the service returns null when required password field is missing.
     */
    @Test
    void testRegisterAdmin_NullPassword() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("admin1");
        request.setPassword(null);
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that admin registration fails when firstname is null.
     * Tests that the service returns null when required firstname field is missing.
     */
    @Test
    void testRegisterAdmin_NullFirstname() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("admin1");
        request.setPassword("password123");
        request.setFirstname(null);
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that admin registration fails when lastname is null.
     * Tests that the service returns null when required lastname field is missing.
     */
    @Test
    void testRegisterAdmin_NullLastname() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("admin1");
        request.setPassword("password123");
        request.setFirstname("John");
        request.setLastname(null);
        request.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that admin registration fails when date of birth is null.
     * Tests that the service returns null when required date of birth field is missing.
     */
    @Test
    void testRegisterAdmin_NullDateOfBirth() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("admin1");
        request.setPassword("password123");
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(null);

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies that duplicate usernames are handled appropriately.
     * Tests that attempting to register an admin with an existing username
     * returns null and prevents duplicate account creation.
     */
    @Test
    void testRegisterAdmin_DuplicateUsername() {
        // Given
        CreateAdminRequestDto request1 = new CreateAdminRequestDto();
        request1.setUsername("admin1");
        request1.setPassword("password123");
        request1.setFirstname("John");
        request1.setLastname("Doe");
        request1.setDateOfBirth(new Date());
        adminService.registerAdmin(request1);

        CreateAdminRequestDto request2 = new CreateAdminRequestDto();
        request2.setUsername("admin1");
        request2.setPassword("password456");
        request2.setFirstname("Jane");
        request2.setLastname("Smith");
        request2.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request2);

        // Then
        assertThat(result).isNull();
    }

    /**
     * Verifies successful retrieval of all admin users.
     * Tests that the service can retrieve a list of all admin users
     * with their personal information correctly populated.
     */
    @Test
    void testGetAdmins_Success() {
        // Given
        CreateAdminRequestDto request1 = new CreateAdminRequestDto();
        request1.setUsername("admin1");
        request1.setPassword("password123");
        request1.setFirstname("John");
        request1.setLastname("Doe");
        request1.setDateOfBirth(new Date());
        adminService.registerAdmin(request1);

        CreateAdminRequestDto request2 = new CreateAdminRequestDto();
        request2.setUsername("admin2");
        request2.setPassword("password456");
        request2.setFirstname("Jane");
        request2.setLastname("Smith");
        request2.setDateOfBirth(new Date());
        adminService.registerAdmin(request2);

        // When
        List<User> admins = adminService.getAdmins();

        // Then
        assertThat(admins).hasSize(2);
        assertThat(admins).extracting("firstname").contains("John", "Jane");
    }

    /**
     * Verifies that empty admin list is returned when no admins exist.
     * Tests that the service returns an empty list when no admin accounts
     * have been created in the database.
     */
    @Test
    void testGetAdmins_EmptyList() {
        // When
        List<User> admins = adminService.getAdmins();

        // Then
        assertThat(admins).isEmpty();
    }

    /**
     * Verifies that creation date is automatically set during admin registration.
     * Tests that the account creation date is properly initialized
     * and set to a recent timestamp.
     */
    @Test
    void testRegisterAdmin_CreationDateSet() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("admin1");
        request.setPassword("password123");
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result.getCreationDate()).isNotNull();
        assertThat(result.getCreationDate()).isAfter(Date.from(Instant.now().minusSeconds(10)));
    }

    /**
     * Verifies that bidirectional relationships are properly established.
     * Tests that the Account and User entities are correctly linked
     * with proper bidirectional references.
     */
    @Test
    void testRegisterAdmin_BidirectionalRelationship() {
        // Given
        CreateAdminRequestDto request = new CreateAdminRequestDto();
        request.setUsername("admin1");
        request.setPassword("password123");
        request.setFirstname("John");
        request.setLastname("Doe");
        request.setDateOfBirth(new Date());

        // When
        Account result = adminService.registerAdmin(request);

        // Then
        assertThat(result.getUser().getAccount()).isEqualTo(result);
        assertThat(result.getUser().getFirstname()).isEqualTo("John");
        assertThat(result.getUser().getLastname()).isEqualTo("Doe");
    }
} 