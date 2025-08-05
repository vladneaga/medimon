package com.medimon.util;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link MyPasswordEncoderFactory}.
 * Tests singleton behavior and password encoding functionality.
 */
class MyPasswordEncoderFactoryTest {

    @Test
    void testGetInstance_ReturnsSameInstance() {
        // Given
        MyPasswordEncoderFactory factory = new MyPasswordEncoderFactory();

        // When
        BCryptPasswordEncoder instance1 = factory.getInstance();
        BCryptPasswordEncoder instance2 = factory.getInstance();

        // Then
        assertThat(instance1).isSameAs(instance2);
    }

    @Test
    void testGetInstance_ReturnsBCryptPasswordEncoder() {
        // Given
        MyPasswordEncoderFactory factory = new MyPasswordEncoderFactory();

        // When
        BCryptPasswordEncoder encoder = factory.getInstance();

        // Then
        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);
    }

    @Test
    void testPasswordEncodingAndMatching() {
        // Given
        MyPasswordEncoderFactory factory = new MyPasswordEncoderFactory();
        BCryptPasswordEncoder encoder = factory.getInstance();
        String rawPassword = "testPassword123";

        // When
        String encodedPassword = encoder.encode(rawPassword);
        boolean matches = encoder.matches(rawPassword, encodedPassword);

        // Then
        assertThat(encodedPassword).isNotEqualTo(rawPassword);
        assertThat(encodedPassword).startsWith("$2a$");
        assertThat(matches).isTrue();
    }

    @Test
    void testMultipleFactories_ReturnDifferentInstances() {
        // Given
        MyPasswordEncoderFactory factory1 = new MyPasswordEncoderFactory();
        MyPasswordEncoderFactory factory2 = new MyPasswordEncoderFactory();

        // When
        BCryptPasswordEncoder encoder1 = factory1.getInstance();
        BCryptPasswordEncoder encoder2 = factory2.getInstance();

        // Then
        assertThat(encoder1).isNotSameAs(encoder2);
    }

    @Test
    void testSameFactory_AlwaysReturnsSameInstance() {
        // Given
        MyPasswordEncoderFactory factory = new MyPasswordEncoderFactory();

        // When
        BCryptPasswordEncoder encoder1 = factory.getInstance();
        BCryptPasswordEncoder encoder2 = factory.getInstance();
        BCryptPasswordEncoder encoder3 = factory.getInstance();

        // Then
        assertThat(encoder1).isSameAs(encoder2);
        assertThat(encoder2).isSameAs(encoder3);
        assertThat(encoder1).isSameAs(encoder3);
    }
} 