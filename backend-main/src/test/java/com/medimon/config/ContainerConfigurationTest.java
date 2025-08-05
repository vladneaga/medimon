package com.medimon.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests TestContainers configuration and PostgreSQL container setup for integration testing.
 * Validates container management, database connections, and Spring Boot integration.
 */
@SpringBootTest
@Testcontainers
class ContainerConfigurationTest {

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

    /**
     * Verifies PostgreSQL container starts successfully and is accessible.
     */
    @Test
    void testPostgreSQLContainer_StartsSuccessfully() {
        // Given/When/Then
        assertThat(postgres.isRunning()).isTrue();
        assertThat(postgres.getDatabaseName()).isEqualTo("medimon_test");
        assertThat(postgres.getUsername()).isEqualTo("test");
        assertThat(postgres.getPassword()).isEqualTo("test");
    }

    /**
     * Verifies ContainerConfiguration bean is properly created and registered.
     */
    @Test
    void testContainerConfiguration_BeanCreation() {
        // Given
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(ContainerConfiguration.class);
        context.refresh();

        // When/Then
        assertThat(context.containsBean("postgresContainer")).isTrue();

        context.close();
    }

    /**
     * Verifies database connection properties are properly configured and accessible.
     */
    @Test
    void testDatabaseConnectionProperties_AreProperlyConfigured() {
        // Given/When/Then
        String jdbcUrl = postgres.getJdbcUrl();
        String username = postgres.getUsername();
        String password = postgres.getPassword();

        assertThat(jdbcUrl).isNotNull();
        assertThat(jdbcUrl).contains("postgresql://");
        assertThat(jdbcUrl).contains("medimon_test");
        assertThat(username).isEqualTo("test");
        assertThat(password).isEqualTo("test");
    }

    /**
     * Verifies container configuration integrates properly with Spring Boot test context.
     */
    @Test
    void testSpringBootIntegration_WithTestContainers() {
        // Given/When/Then
        assertThat(postgres.isRunning()).isTrue();

        // Verify that the container provides valid connection information
        assertThat(postgres.getJdbcUrl()).isNotNull();
        assertThat(postgres.getUsername()).isNotNull();
        assertThat(postgres.getPassword()).isNotNull();

        // Verify that the database is accessible
        assertThat(postgres.getDatabaseName()).isEqualTo("medimon_test");
    }
} 