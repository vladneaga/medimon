package com.medimon.amq.conf;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests WebSocket configuration and STOMP message broker setup for real-time communication.
 * Validates bean registration, singleton pattern, and interface implementation.
 */
class WebSocketConfigTest {

    /**
     * Verifies WebSocket configuration bean is properly registered and available.
     */
    @Test
    void testWebSocketConfigBeanExists() {
        // Given
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(com.medimon.amq.conf.WebSocketConfig.class);
        context.refresh();

        // When
        WebSocketMessageBrokerConfigurer config = context.getBean(WebSocketMessageBrokerConfigurer.class);

        // Then
        assertThat(config).isNotNull();
        assertThat(config).isInstanceOf(com.medimon.amq.conf.WebSocketConfig.class);

        context.close();
    }

    /**
     * Verifies WebSocket configuration follows singleton pattern.
     */
    @Test
    void testWebSocketConfigIsSingleton() {
        // Given
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(com.medimon.amq.conf.WebSocketConfig.class);
        context.refresh();

        // When
        WebSocketMessageBrokerConfigurer config1 = context.getBean(WebSocketMessageBrokerConfigurer.class);
        WebSocketMessageBrokerConfigurer config2 = context.getBean(WebSocketMessageBrokerConfigurer.class);

        // Then
        assertThat(config1).isSameAs(config2);

        context.close();
    }

    /**
     * Verifies WebSocket configuration implements correct interface.
     */
    @Test
    void testWebSocketConfigImplementsCorrectInterface() {
        // Given
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(com.medimon.amq.conf.WebSocketConfig.class);
        context.refresh();

        // When
        WebSocketMessageBrokerConfigurer config = context.getBean(WebSocketMessageBrokerConfigurer.class);

        // Then
        assertThat(config).isInstanceOf(com.medimon.amq.conf.WebSocketConfig.class);

        context.close();
    }
} 