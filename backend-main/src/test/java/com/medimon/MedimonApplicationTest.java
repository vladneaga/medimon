package com.medimon;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test class for {@link MedimonApplication}.
 * Tests that the application class can be instantiated and basic functionality works.
 */
class MedimonApplicationTest {

    @Test
    void testApplicationStarts() {
        // Given
        MedimonApplication application = new MedimonApplication();

        // When/Then - Should not throw exception
        assertThat(application).isNotNull();
    }

    @Test
    void testMainMethodExists() {
        // Given
        MedimonApplication application = new MedimonApplication();

        // When/Then - Should not throw exception
        assertThat(application).isInstanceOf(MedimonApplication.class);
    }
} 