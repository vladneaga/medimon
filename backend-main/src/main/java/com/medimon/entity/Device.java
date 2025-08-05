package com.medimon.entity;

import com.medimon.constants.DeviceStatus;
import jakarta.persistence.*;

import java.io.Serializable;

/**
 * Represents a device.
 * This entity stores information about a device, its  status,
 * and its associations with an account for authentication and a patient.
 */
@Entity
public class Device extends BaseEntity implements Serializable {

    @OneToOne(mappedBy = "device", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Account account;

    @OneToOne(mappedBy = "device", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Patient patient;

    @Enumerated(EnumType.STRING)
    private DeviceStatus status;

     @Column(name = "description")
     private String description;


    public Device() {
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public Account getAccount() {
        return account;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
