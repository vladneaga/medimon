package com.medimon.controller;

import com.medimon.dto.response.CreateDeviceResponseDto;
import com.medimon.entity.Device;
import com.medimon.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing device related operations such as listing,
 * assigning, unassign, and deleting devices.
 */
@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/devices")
public class DeviceController {
    private static final Logger logger = LoggerFactory.getLogger(DeviceController.class);

    private final DeviceService deviceService;

    @Autowired
    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    /**
     * Returns a list of all registered devices
     *
     * @return a list of {@link CreateDeviceResponseDto}
     */
    @GetMapping
    public ResponseEntity<List<CreateDeviceResponseDto>> getAllDevices() {
        logger.info("GET /devices - Retrieving all devices");

        List<Device> devices = deviceService.getDevices();

        List<CreateDeviceResponseDto> responseList =
                devices.stream()
                        .map(
                                device -> {
                                    CreateDeviceResponseDto dto = new CreateDeviceResponseDto();
                                    dto.setId(device.getId());
                                    dto.setStatus(device.getStatus());
                                    dto.setDescription(device.getDescription());
                                    if (device.getAccount() != null) {
                                        dto.setUsername(device.getAccount().getUsername());
                                    }
                                    if (device.getPatient() != null) dto.setPatientId(device.getPatient().getId());
                                    return dto;
                                })
                        .toList();

        logger.info("GET /devices - Successfully retrieved {} devices", responseList.size());
        return ResponseEntity.ok(responseList);
    }

    /**
     * Retrieves the details of a specific device by its ID.
     *
     * @param deviceId the ID of the device
     * @return HTTP response containing the device details or an error message
     */
    @GetMapping("/{id}")
    public ResponseEntity<CreateDeviceResponseDto> getDevice(@PathVariable("id") Long deviceId) {
        logger.info("GET /devices/{} - Retrieving device", deviceId);

        Optional<Device> deviceOptional = deviceService.getDevice(deviceId);
        CreateDeviceResponseDto res = new CreateDeviceResponseDto();

        if (deviceOptional.isPresent()) {
            Device device = deviceOptional.get();
            res.setId(device.getId());
            res.setStatus(device.getStatus());
            res.setDescription(device.getDescription());
            if (device.getAccount() != null) {
                res.setUsername(device.getAccount().getUsername());
            }
            if (device.getPatient() != null) res.setPatientId(device.getPatient().getId());
            logger.info("GET /devices/{} - Successfully retrieved device", deviceId);
            return ResponseEntity.ok(res);
        } else {
            logger.warn("GET /devices/{} - Device not found", deviceId);
            res.setMessage("Device not found.");
            return ResponseEntity.status(404).body(res);
        }
    }

    /**
     * Retrieves a list of all currently active devices.
     *
     * @return HTTP response with list of active devices
     */
    @GetMapping("/active")
    public ResponseEntity<List<CreateDeviceResponseDto>> getActiveDevices() {
        logger.info("GET /devices/active - Retrieving active devices");

        List<Device> activeDevices = deviceService.getActiveDevices();

        List<CreateDeviceResponseDto> responseList =
                activeDevices.stream()
                        .map(
                                device -> {
                                    CreateDeviceResponseDto dto = new CreateDeviceResponseDto();
                                    dto.setId(device.getId());
                                    dto.setStatus(device.getStatus());
                                    dto.setDescription(device.getDescription());
                                    if (device.getPatient() != null) dto.setPatientId(device.getPatient().getId());
                                    return dto;
                                })
                        .toList();

        logger.info("GET /devices/active - Successfully retrieved {} active devices", responseList.size());
        return ResponseEntity.ok(responseList);
    }


    /**
     * Retrieves a list of all currently inactive devices.
     *
     * @return HTTP response with list of inactive devices
     */
    @GetMapping("/inactive")
    public ResponseEntity<List<CreateDeviceResponseDto>> getInactiveDevices() {
        logger.info("GET /devices/inactive - Retrieving inactive devices");

        List<Device> inactiveDevices = deviceService.getInactiveDevices();

        List<CreateDeviceResponseDto> responseList =
                inactiveDevices.stream()
                        .map(
                                device -> {
                                    CreateDeviceResponseDto dto = new CreateDeviceResponseDto();
                                    dto.setId(device.getId());
                                    dto.setStatus(device.getStatus());
                                    dto.setDescription(device.getDescription());
                                    if (device.getPatient() != null) dto.setPatientId(device.getPatient().getId());
                                    return dto;
                                })
                        .toList();

        logger.info("GET /devices/inactive - Successfully retrieved {} inactive devices", responseList.size());
        return ResponseEntity.ok(responseList);
    }

    /**
     * Assigns a device to a patient.
     *
     * @param patientId the ID of the patient
     * @param deviceId  the ID of the device
     * @return HTTP response indicating success or failure
     */
    @PatchMapping("/{deviceId}/assign/{patientId}")
    public ResponseEntity<String> assignDevice(
            @PathVariable("patientId") Long patientId, @PathVariable("deviceId") Long deviceId) {
        logger.info("PATCH /devices/{}/assign/{} - Assigning device to patient", deviceId, patientId);

        boolean success = deviceService.assignDevice(patientId, deviceId);

        if (!success) {
            logger.warn("PATCH /devices/{}/assign/{} - Failed to assign device to patient", deviceId, patientId);
            return ResponseEntity.status(404)
                    .body("Could not assign device. Patient or device not found.");
        }

        logger.info("PATCH /devices/{}/assign/{} - Successfully assigned device to patient", deviceId, patientId);
        return ResponseEntity.ok("Device successfully assigned to patient.");
    }

    /**
     * Unassign a device from its assigned patient.
     *
     * @param deviceId the ID of the device to release
     * @return HTTP response indicating success or failure
     */
    @PatchMapping("/{deviceId}/unassign")
    public ResponseEntity<String> unassignDevice(@PathVariable("deviceId") Long deviceId) {
        logger.info("PATCH /devices/{}/unassign - Unassigning device", deviceId);

        boolean success = deviceService.releaseDevice(deviceId);

        if (!success) {
            logger.warn("PATCH /devices/{}/unassign - Failed to unassign device", deviceId);
            return ResponseEntity.status(404)
                    .body("Could not unassign device. Device or patient not found.");
        }

        logger.info("PATCH /devices/{}/unassign - Successfully unassigned device", deviceId);
        return ResponseEntity.ok("Device successfully unassigned.");
    }

    /**
     * Deletes an inactive device from the system.
     *
     * @param deviceId the ID of the device to delete
     * @return HTTP response indicating success or failure
     */
    @DeleteMapping("/{deviceId}")
    public ResponseEntity<String> deleteInactiveDevice(@PathVariable("deviceId") Long deviceId) {
        logger.info("DELETE /devices/{} - Deleting inactive device", deviceId);

        boolean deleted = deviceService.deleteInactiveDeviceById(deviceId);

        if (deleted) {
            logger.info("DELETE /devices/{} - Successfully deleted inactive device", deviceId);
            return ResponseEntity.ok("Device and associated account deleted successfully.");
        } else {
            logger.warn("DELETE /devices/{} - Failed to delete device (not found or still active)", deviceId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found or still active.");
        }
    }
}
