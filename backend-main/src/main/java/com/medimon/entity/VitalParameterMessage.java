package com.medimon.entity;

import com.medimon.amq.util.JsonListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a message containing vital parameter data,
 * such as a single numeric value (e.g. temperature, pulse, oxygen)
 * or a list of ECG (electrocardiogram) values.
 * Used to store data received from clients, including the timestamp, client identifier, and the value(s).
 */
@Entity
@Table(name = "vital_parameter_messages")
public class VitalParameterMessage extends BaseEntity {

    private double value;
    private long unixTime;
    private String clientId;

    @Column(columnDefinition = "TEXT")
    @Convert(converter = JsonListConverter.class)
    private List<Double> ecgValues = new ArrayList<>();

    public VitalParameterMessage() {
    }

    public VitalParameterMessage(double value, long unixTime) {
        this.value = value;
        this.unixTime = unixTime;
    }

    //constructor for ecg values
    public VitalParameterMessage(List<Double> ecgValues, long unixTime) {
        this.ecgValues = ecgValues;
        this.unixTime = unixTime;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public long getUnixTime() {
        return unixTime;
    }

    public void setUnixTime(long unixTime) {
        this.unixTime = unixTime;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public List<Double> getEcgValues() {
        return ecgValues;
    }

    public void setEcgValues(List<Double> ecgValues) {
        this.ecgValues = ecgValues;
    }

    @Override
    public String toString() {
        if (ecgValues != null) {
            return unixTime + " | " + ecgValues + " | " + clientId;
        } else {
            return unixTime + " | " + value + " | " + clientId;
        }
    }
}