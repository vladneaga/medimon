package com.medimon.entity;

import com.medimon.constants.ParameterType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "default_threshold", uniqueConstraints = @UniqueConstraint(columnNames = "parameter_type"))
public class DefaultThreshold extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "parameter_type", nullable = false)
    private ParameterType parameterType;

    @Column(name = "min_value")
    private double minValue;

    @Column(name = "max_value")
    private double maxValue;

    public DefaultThreshold() {
    }

    public DefaultThreshold(ParameterType parameterType, double minValue, double maxValue) {
        this.parameterType = parameterType;
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public ParameterType getParameterType() {
        return parameterType;
    }

    public void setParameterType(ParameterType parameterType) {
        this.parameterType = parameterType;
    }

    public double getMinValue() {
        return minValue;
    }

    public double getMaxValue() {
        return maxValue;
    }

    public void setMinValue(double minValue) {
        this.minValue = minValue;
    }

    public void setMaxValue(double maxValue) {
        this.maxValue = maxValue;
    }


}
