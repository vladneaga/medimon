package com.medimon.amq.conf;

import com.medimon.amq.util.VitalParameterConverter;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests RabbitMQ configuration and message converter setup for AMQP messaging.
 * Validates bean registration, singleton pattern, and converter functionality.
 */
class RabbitMQConfigTest {

    /**
     * Verifies custom message converter bean is properly registered and available.
     */
    @Test
    void testCustomMessageConverterBeanExists() {
        // Given
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(com.medimon.amq.conf.RabbitMQConfig.class);
        context.refresh();

        // When
        MessageConverter converter = context.getBean(MessageConverter.class);

        // Then
        assertThat(converter).isNotNull();
        assertThat(converter).isInstanceOf(VitalParameterConverter.class);

        context.close();
    }

    /**
     * Verifies custom message converter bean follows singleton pattern.
     */
    @Test
    void testCustomMessageConverterBeanIsSingleton() {
        // Given
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(com.medimon.amq.conf.RabbitMQConfig.class);
        context.refresh();

        // When
        MessageConverter converter1 = context.getBean(MessageConverter.class);
        MessageConverter converter2 = context.getBean(MessageConverter.class);

        // Then
        assertThat(converter1).isSameAs(converter2);

        context.close();
    }

    /**
     * Verifies registered message converter bean is of correct type.
     */
    @Test
    void testVitalParameterConverterBeanType() {
        // Given
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(com.medimon.amq.conf.RabbitMQConfig.class);
        context.refresh();

        // When
        MessageConverter converter = context.getBean(MessageConverter.class);

        // Then
        assertThat(converter).isInstanceOf(VitalParameterConverter.class);
        assertThat(converter).isInstanceOf(MessageConverter.class);

        context.close();
    }
} 