package com.medimon.service;

import com.medimon.config.ContainerConfiguration;
import com.medimon.dto.request.CreatePhysicianRequestDto;
import com.medimon.entity.Account;
import com.medimon.entity.User;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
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

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link PhysicianService}.
 * Tests physician management operations and user account functionality.
 * Validates physician creation, editing, retrieval, and deletion operations.
 * Uses TestContainers with PostgreSQL for database testing and AssertJ for fluent assertions.
 * Tests both successful operations and error handling for invalid scenarios.
 */
@SpringBootTest
@Import(ContainerConfiguration.class)
@EnabledIfDockerAvailable
@Testcontainers
class PhysicianServiceTest {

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
    private PhysicianService physicianService;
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
     * Verifies successful physician creation with valid input data.
     * Tests that a physician account can be created with proper username, password,
     * personal information, and role assignment.
     */
    @Test
    void testCreatePhysician_Success() {
        CreatePhysicianRequestDto dto = new CreatePhysicianRequestDto();
        dto.setUsername("doc1");
        dto.setPassword("pw1");
        dto.setFirstname("John");
        dto.setLastname("Doe");
        dto.setDateOfBirth(new Date());
        Account account = physicianService.createPhysician(dto);
        assertThat(account).isNotNull();
        assertThat(account.getUsername()).isEqualTo("doc1");
        assertThat(account.getUser()).isNotNull();
        assertThat(account.getUser().getFirstname()).isEqualTo("John");
    }

    /**
     * Verifies that duplicate physician usernames are handled appropriately.
     * Tests that attempting to create a physician with an existing username
     * returns null and prevents duplicate account creation.
     */
    @Test
    void testCreatePhysician_DuplicateUsername() {
        CreatePhysicianRequestDto dto = new CreatePhysicianRequestDto();
        dto.setUsername("doc1");
        dto.setPassword("pw1");
        dto.setFirstname("John");
        dto.setLastname("Doe");
        dto.setDateOfBirth(new Date());
        physicianService.createPhysician(dto);
        // Try again with same username
        Account duplicate = physicianService.createPhysician(dto);
        assertThat(duplicate).isNull();
    }

    /**
     * Verifies successful physician editing with valid input data.
     * Tests that an existing physician can be updated with new personal information,
     * username, and password while preserving the account relationship.
     */
    @Test
    void testEditPhysician_Success() {
        CreatePhysicianRequestDto dto = new CreatePhysicianRequestDto();
        dto.setUsername("doc1");
        dto.setPassword("pw1");
        dto.setFirstname("John");
        dto.setLastname("Doe");
        dto.setDateOfBirth(new Date());
        Account account = physicianService.createPhysician(dto);
        User user = account.getUser();

        CreatePhysicianRequestDto editDto = new CreatePhysicianRequestDto();
        editDto.setUsername("doc2");
        editDto.setPassword("pw2");
        editDto.setFirstname("Jane");
        editDto.setLastname("Smith");
        editDto.setDateOfBirth(new Date());
        Account edited = physicianService.editPhysician(user.getId(), editDto);
        assertThat(edited).isNotNull();
        assertThat(edited.getUsername()).isEqualTo("doc2");
        assertThat(edited.getUser().getFirstname()).isEqualTo("Jane");
    }

    /**
     * Verifies that editing non-existent physicians returns null.
     * Tests that attempting to edit a physician that doesn't exist
     * returns null without throwing exceptions.
     */
    @Test
    void testEditPhysician_NotFound() {
        CreatePhysicianRequestDto editDto = new CreatePhysicianRequestDto();
        editDto.setUsername("doc2");
        editDto.setPassword("pw2");
        editDto.setFirstname("Jane");
        editDto.setLastname("Smith");
        editDto.setDateOfBirth(new Date());
        Account edited = physicianService.editPhysician(999L, editDto);
        assertThat(edited).isNull();
    }

    /**
     * Verifies successful retrieval of a specific physician by ID.
     * Tests that a physician can be found and retrieved using their unique identifier.
     */
    @Test
    void testFindById() {
        CreatePhysicianRequestDto dto = new CreatePhysicianRequestDto();
        dto.setUsername("doc1");
        dto.setPassword("pw1");
        dto.setFirstname("John");
        dto.setLastname("Doe");
        dto.setDateOfBirth(new Date());
        Account account = physicianService.createPhysician(dto);
        User user = account.getUser();
        Optional<User> found = physicianService.findById(user.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getFirstname()).isEqualTo("John");
    }

    /**
     * Verifies successful retrieval of all physicians.
     * Tests that the service can retrieve a list of all physicians
     * with their personal information correctly populated.
     */
    @Test
    void testFindAll() {
        CreatePhysicianRequestDto dto1 = new CreatePhysicianRequestDto();
        dto1.setUsername("doc1");
        dto1.setPassword("pw1");
        dto1.setFirstname("John");
        dto1.setLastname("Doe");
        dto1.setDateOfBirth(new Date());
        physicianService.createPhysician(dto1);
        CreatePhysicianRequestDto dto2 = new CreatePhysicianRequestDto();
        dto2.setUsername("doc2");
        dto2.setPassword("pw2");
        dto2.setFirstname("Jane");
        dto2.setLastname("Smith");
        dto2.setDateOfBirth(new Date());
        physicianService.createPhysician(dto2);
        List<User> physicians = physicianService.findAll();
        assertThat(physicians).hasSize(2);
        assertThat(physicians).extracting("firstname").containsExactlyInAnyOrder("John", "Jane");
    }

    /**
     * Verifies successful physician deletion by ID.
     * Tests that a physician can be deleted from the system
     * and is properly removed from the database.
     */
    @Test
    void testDeletePhysicianById() {
        CreatePhysicianRequestDto dto = new CreatePhysicianRequestDto();
        dto.setUsername("doc1");
        dto.setPassword("pw1");
        dto.setFirstname("John");
        dto.setLastname("Doe");
        dto.setDateOfBirth(new Date());
        Account account = physicianService.createPhysician(dto);
        User user = account.getUser();
        boolean deleted = physicianService.deletePhysicianById(user.getId());
        assertThat(deleted).isTrue();
        assertThat(userRepository.findById(user.getId())).isEmpty();
    }

    /**
     * Verifies that deleting non-existent physicians returns false.
     * Tests that attempting to delete a physician that doesn't exist
     * returns false without throwing exceptions.
     */
    @Test
    void testDeletePhysicianById_NotFound() {
        boolean deleted = physicianService.deletePhysicianById(999L);
        assertThat(deleted).isFalse();
    }
} 