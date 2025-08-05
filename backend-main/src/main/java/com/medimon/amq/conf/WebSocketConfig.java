package com.medimon.amq.conf;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;


/**
 * Configures the WebSocket messaging for the application.
 * Enables the STOMP message broker and registers endpoints for clients to connect via WebSocket
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Registers the STOMP endpoint that clients use to connect to the WebSocket server.
     *
     * @param registry the registry to which the endpoint will be added
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/data").setAllowedOrigins(
                        "http://localhost:3000",
                        "http://127.0.0.1:3000")
                .withSockJS()
                .setInterceptors(new HttpSessionHandshakeInterceptor());
    }

    /**
     * Configures the message broker for routing messages from the server to clients or from clients to server.
     * {@code /app} - prefix for messages sent from clients to server.
     * {@code /topic} - prefix for messages sent from the server to subscribed clients.
     *
     * @param registry the {@link MessageBrokerRegistry} to configure
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }
}
