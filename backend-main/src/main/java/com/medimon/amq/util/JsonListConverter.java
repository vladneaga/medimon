package com.medimon.amq.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.io.IOException;
import java.util.List;

/**
 * JPA attribute converter for serializing and deserializing a {@link List} of {@link Double}
 * values to and from a JSON {@link String} representation in the database.
 */
@Converter
public class JsonListConverter implements AttributeConverter<List<Double>, String> {
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Converts a List of Double values into a JSON string for storing in the database.
     *
     * @param attribute the List of Double values to convert
     * @return the JSON string representation of the list, or {@code null} if input is null
     * @throws RuntimeException if the list cannot be converted to JSON
     */
    @Override
    public String convertToDatabaseColumn(List<Double> attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Converts a JSON string from the database back into a List of Double values.
     *
     * @param dbData the JSON string from the database column
     * @return the deserialized List of Double values, or {@code null} if input is null or empty
     * @throws RuntimeException if the JSON cannot be parsed
     */
    @Override
    public List<Double> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return null;
        }

        try {
            return objectMapper.readValue(dbData, new TypeReference<List<Double>>() {
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
