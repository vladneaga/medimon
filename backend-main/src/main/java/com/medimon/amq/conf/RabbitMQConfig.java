package com.medimon.amq.conf;

import com.medimon.amq.util.VitalParameterConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for setting up RabbitMQ components.
 * Registers a custom {@link MessageConverter} that is used to convert
 * {@link com.medimon.entity.VitalParameterMessage} objects to and from JSON.
 */
@Configuration
public class RabbitMQConfig {

    /**
     * Creates a custom MessageConverter bean using {@link VitalParameterConverter}.
     *
     * @return a MessageConverter to handle the conversion of vital parameter messages
     */
    @Bean
    public MessageConverter customMessageConverter() {
        return new VitalParameterConverter();
    }
}
