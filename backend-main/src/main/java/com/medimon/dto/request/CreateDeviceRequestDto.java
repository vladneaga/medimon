package com.medimon.dto.request;

/**
 * Data Transfer Object for requests to create a new device.
 */
public class CreateDeviceRequestDto {
    private String status;
    private String username;
    private String description;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
