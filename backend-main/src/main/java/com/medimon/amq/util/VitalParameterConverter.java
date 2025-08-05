package com.medimon.amq.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.medimon.entity.VitalParameterMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.lang.NonNull;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Converts {@link VitalParameterMessage} to JSON and vice versa.
 */
public class VitalParameterConverter implements MessageConverter {

    private static final Logger logger = LoggerFactory.getLogger(VitalParameterConverter.class);

    /**
     * Converts the given object to a RabbitMQ {@link Message} by serializing it into JSON.
     *
     * @param o                 the object to convert ({@link VitalParameterMessage})
     * @param messageProperties the message properties containing metadata of the message
     * @return a {@link Message} containing the JSON representation of the object
     * @throws MessageConversionException if serialization fails
     */
    @Override
    @NonNull
    public Message toMessage(@NonNull Object o, @NonNull MessageProperties messageProperties)
            throws MessageConversionException {
        try {
            VitalParameterMessage customMessage = (VitalParameterMessage) o;
            ObjectMapper objectMapper = new ObjectMapper();
            return new Message(objectMapper.writeValueAsBytes(customMessage), messageProperties);
        } catch (JsonProcessingException e) {
            logger.error(e.getLocalizedMessage(), e);
            throw new MessageConversionException(e.getLocalizedMessage());
        }
    }

    /**
     * Converts the given RabbitMQ {@link Message} back to an object by deserializing its JSON message.
     *
     * @param message the message containing a JSON representation of a {@link VitalParameterMessage}
     * @return the deserialized {@link VitalParameterMessage} object
     * @throws MessageConversionException if deserialization fails
     */
    @Override
    @NonNull
    public Object fromMessage(@NonNull Message message) throws MessageConversionException {

        try {
            // get  raw json msg body from msg
            byte[] msg = message.getBody();
            ObjectMapper objectMapper = new ObjectMapper();

            // deserialize object into object of type VitalParameterMessage
            // checks the given attributes & calls the corresponding setter method
            return objectMapper.readValue(msg, VitalParameterMessage.class);
        } catch (IOException e) {
            logger.error(e.getLocalizedMessage(), e);
            throw new MessageConversionException(e.getLocalizedMessage());
        }
    }
}
