package com.medimon.amq.util;

import com.medimon.entity.VitalParameterMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConversionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test class for {@link VitalParameterConverter}.
 * Tests JSON conversion functionality for RabbitMQ message processing.
 * Validates serialization, deserialization, and error handling for vital parameter messages.
 * Uses AssertJ for fluent assertions and comprehensive test coverage.
 */
class VitalParameterConverterTest {

    private VitalParameterConverter converter;

    /**
     * Sets up the test environment before each test method.
     * Initializes a fresh instance of VitalParameterConverter for each test.
     */
    @BeforeEach
    void setUp() {
        converter = new VitalParameterConverter();
    }

    /**
     * Verifies successful conversion of VitalParameterMessage to RabbitMQ Message.
     * Tests that a valid VitalParameterMessage object can be serialized to JSON
     * and wrapped in a RabbitMQ Message with proper message properties.
     */
    @Test
    void testToMessage_Success() {
        // Given
        VitalParameterMessage vitalMessage = new VitalParameterMessage(75, System.currentTimeMillis());
        vitalMessage.setClientId("client001");
        MessageProperties properties = new MessageProperties();

        // When
        Message message = converter.toMessage(vitalMessage, properties);

        // Then
        assertThat(message).isNotNull();
        assertThat(message.getBody()).isNotNull();
        assertThat(message.getBody().length).isGreaterThan(0);
    }

    /**
     * Verifies successful conversion of RabbitMQ Message back to VitalParameterMessage.
     * Tests that a RabbitMQ Message containing JSON data can be deserialized
     * back to a VitalParameterMessage object with all properties preserved.
     */
    @Test
    void testFromMessage_Success() {
        // Given
        VitalParameterMessage originalMessage = new VitalParameterMessage(75, System.currentTimeMillis());
        originalMessage.setClientId("client001");
        MessageProperties properties = new MessageProperties();
        Message message = converter.toMessage(originalMessage, properties);

        System.out.println(new String(message.getBody()));

        // When
        Object result = converter.fromMessage(message);

        // Then
        assertThat(result).isInstanceOf(VitalParameterMessage.class);
        VitalParameterMessage convertedMessage = (VitalParameterMessage) result;
        assertThat(convertedMessage.getValue()).isEqualTo(75);
        assertThat(convertedMessage.getClientId()).isEqualTo("client001");
    }

    /**
     * Verifies that null input objects are handled appropriately.
     * Tests that when null is passed to the converter, it creates a message
     * with "null" JSON content instead of throwing an exception.
     */
    @Test
    void testToMessage_WithNullObject() {
        // Given
        MessageProperties properties = new MessageProperties();

        // When
        Message message = converter.toMessage(null, properties);

        // Then
        assertThat(message).isNotNull();
        assertThat(message.getBody()).isNotNull();
        // Jackson serializes null as "null" string, so we expect a message with "null" content
        assertThat(new String(message.getBody())).isEqualTo("null");
    }

    /**
     * Verifies that objects of incorrect type are handled with appropriate exceptions.
     * Tests that when a non-VitalParameterMessage object is passed, the converter
     * throws a ClassCastException during the casting operation.
     */
    @Test
    void testToMessage_WithWrongObjectType() {
        // Given
        String wrongObject = "not a VitalParameterMessage";
        MessageProperties properties = new MessageProperties();

        // When/Then
        assertThatThrownBy(() -> converter.toMessage(wrongObject, properties))
                .isInstanceOf(ClassCastException.class);
    }

    /**
     * Verifies that invalid JSON in message bodies is handled with appropriate exceptions.
     * Tests that when a message contains malformed JSON data, the converter
     * throws a MessageConversionException during deserialization.
     */
    @Test
    void testFromMessage_WithInvalidJson() {
        // Given
        byte[] invalidJson = "invalid json".getBytes();
        MessageProperties properties = new MessageProperties();
        Message message = new Message(invalidJson, properties);

        // When/Then
        assertThatThrownBy(() -> converter.fromMessage(message))
                .isInstanceOf(MessageConversionException.class);
    }

    /**
     * Verifies complete round-trip conversion preserves all data integrity.
     * Tests that a VitalParameterMessage can be converted to a RabbitMQ Message
     * and then back to a VitalParameterMessage without losing any data.
     */
    @Test
    void testRoundTripConversion() {
        // Given
        VitalParameterMessage originalMessage = new VitalParameterMessage(120, System.currentTimeMillis());
        originalMessage.setClientId("testClient");
        MessageProperties properties = new MessageProperties();

        // When
        Message message = converter.toMessage(originalMessage, properties);
        VitalParameterMessage convertedMessage = (VitalParameterMessage) converter.fromMessage(message);

        // Then
        assertThat(convertedMessage.getValue()).isEqualTo(originalMessage.getValue());
        assertThat(convertedMessage.getUnixTime()).isEqualTo(originalMessage.getUnixTime());
        assertThat(convertedMessage.getClientId()).isEqualTo(originalMessage.getClientId());
    }

    /**
     * Verifies conversion with empty message properties.
     * Tests that the converter can handle messages with empty or default
     * MessageProperties without any issues.
     */
    @Test
    void testToMessage_WithEmptyMessageProperties() {
        // Given
        VitalParameterMessage vitalMessage = new VitalParameterMessage(80, System.currentTimeMillis());
        vitalMessage.setClientId("client002");
        MessageProperties properties = new MessageProperties();

        // When
        Message message = converter.toMessage(vitalMessage, properties);

        // Then
        assertThat(message).isNotNull();
        assertThat(message.getMessageProperties()).isEqualTo(properties);
    }

    /**
     * Verifies that empty message bodies are handled appropriately.
     * Tests that when a message has an empty body, the converter
     * throws a MessageConversionException during deserialization.
     */
    @Test
    void testFromMessage_WithEmptyBody() {
        // Given
        byte[] emptyBody = new byte[0];
        MessageProperties properties = new MessageProperties();
        Message message = new Message(emptyBody, properties);

        // When/Then
        assertThatThrownBy(() -> converter.fromMessage(message))
                .isInstanceOf(MessageConversionException.class);
    }
} 