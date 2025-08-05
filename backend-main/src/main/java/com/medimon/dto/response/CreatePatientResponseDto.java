package com.medimon.dto.response;

import java.util.Date;
import java.util.List;

/**
 * Data Transfer Object for responses after creating a new patient.
 */
public class CreatePatientResponseDto {
    private Long id;
    private String firstname;
    private String lastname;
    private Date admissionDate;
    private Date dateOfBirth;
    private String message;
    private Long deviceId;

    private List<ThresholdResponseDto> thresholds;

    public List<ThresholdResponseDto> getThresholds() {
        return thresholds;
    }

    public void setThresholds(List<ThresholdResponseDto> thresholds) {
        this.thresholds = thresholds;
    }


    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public Date getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(Date admissionDate) {
        this.admissionDate = admissionDate;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }
}
