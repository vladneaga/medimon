package com.medimon.entity;

import com.medimon.constants.ParameterType;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Represents a ({@link ParameterType} of the measure vital parameter.
 * This class is needed for defining thresholds and classify the incoming data.
 */
@Entity
public class VitalParameter extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "parameterType", nullable = false)
    private ParameterType parameterType;

    protected VitalParameter() {
    }

    public VitalParameter(ParameterType parameterType) {
        this.parameterType = parameterType;
    }

    public ParameterType getParameterType() {
        return parameterType;
    }
}
