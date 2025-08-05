package com.medimon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * This class represents upper and lower threshold value for a vital parameter for specific patient.
 * This  allows personalized alerts.
 */
@Entity
public class Threshold extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "vitalParameter", nullable = false)
    private VitalParameter vitalParameter;

    @Column(name = "min_value")
    private double minValue;

    @Column(name = "max_value")
    private double maxValue;

    @Column(name = "is_default")
    private boolean isDefault = true;

    public Threshold() {
    }

    public Threshold(Patient patient, VitalParameter vitalparameter) {
        this.patient = patient;
        this.vitalParameter = vitalparameter;
    }

    public Patient getPatient() {
        return patient;
    }

    public VitalParameter getVitalParameter() {
        return vitalParameter;
    }

    public double getMinValue() {
        return minValue;
    }

    public double getMaxValue() {
        return maxValue;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public void setVitalParameter(VitalParameter vitalparameter) {
        this.vitalParameter = vitalparameter;
    }

    public void setMinValue(double minValue) {
        this.minValue = minValue;
    }

    public void setMaxValue(double maxValue) {
        this.maxValue = maxValue;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }
}
