package com.medimon.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.ConfigurableEnvironment;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class ContainerConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer(ConfigurableEnvironment environment) {
        final PostgreSQLContainer<?> container = new PostgreSQLContainer<>(DockerImageName.parse("postgres:latest"));

        //explicitly start the container, so the environment properties are available
        container.start();

        // override environment properties
        environment.getSystemProperties().put("spring.datasource.url", container.getJdbcUrl());
        environment.getSystemProperties().put("spring.datasource.username", container.getUsername());
        environment.getSystemProperties().put("spring.datasource.password", container.getPassword());

        return container;
    }

}

