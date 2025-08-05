package com.medimon.dto.request;


/**
 * Data Transfer Object for requests to change the threshold values.
 */
public class ThresholdRequestDto {
    private double minValue;
    private double maxValue;

    public double getMinValue() {
        return minValue;
    }

    public void setMinValue(double minValue) {
        this.minValue = minValue;
    }

    public double getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(double maxValue) {
        this.maxValue = maxValue;
    }

}
