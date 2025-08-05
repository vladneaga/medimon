package com.medimon.controller;

import com.medimon.dto.request.CreateAdminRequestDto;
import com.medimon.dto.request.CreateDeviceRequestDto;
import com.medimon.dto.request.CreatePhysicianRequestDto;
import com.medimon.dto.response.CreateAdminResponseDto;
import com.medimon.dto.response.CreateDeviceResponseDto;
import com.medimon.dto.response.CreatePhysicianResponseDto;
import com.medimon.entity.Account;
import com.medimon.entity.Device;
import com.medimon.entity.User;
import com.medimon.service.AdminService;
import com.medimon.service.DeviceService;
import com.medimon.service.PhysicianService;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST controller for admin-related operations such as creating, editing, and retrieving
 * physicians and devices. Handles authenticated admin actions.
 */
@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/admins")
public class AdminController {
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final PhysicianService physicianService;
    private final DeviceService deviceService;
    private final AdminService adminService;

    @Autowired
    public AdminController(
            PhysicianService physicianService,
            DeviceService deviceService,
            AdminService adminService) {
        this.physicianService = physicianService;
        this.deviceService = deviceService;
        this.adminService = adminService;
    }

    /**
     * Retrieves a list of all admins.
     *
     * @return list of {@link CreateAdminResponseDto}
     */
    @GetMapping
    public ResponseEntity<List<CreateAdminResponseDto>> getAdmins() {
        logger.info("GET /admins - Retrieving all admins");
        List<User> admins = adminService.getAdmins();
        List<CreateAdminResponseDto> dtos = admins.stream()
                .map(admin -> {
                    Account account = admin.getAccount();
                    CreateAdminResponseDto dto = new CreateAdminResponseDto();
                    dto.setId(admin.getId());
                    dto.setUsername(account.getUsername());
                    dto.setRole(account.getRole());
                    dto.setFirstname(admin.getFirstname());
                    dto.setLastname(admin.getLastname());
                    dto.setDateOfBirth(admin.getDateOfBirth());
                    return dto;
                })
                .collect(Collectors.toList());
        logger.info("GET /admins - Successfully retrieved {} admins", dtos.size());
        return ResponseEntity.ok(dtos);
    }


    /**
     * Creates a new admin user.
     *
     * @param req request payload containing admin registration data
     * @return HTTP response with admin details or error
     */
    @PostMapping
    public ResponseEntity<CreateAdminResponseDto> createAdmin(
            @RequestBody CreateAdminRequestDto req) {
        logger.info("POST /admins - Creating new admin with username: {}", req.getUsername());

        Account account = adminService.registerAdmin(req);
        CreateAdminResponseDto response = new CreateAdminResponseDto();
        if (account == null) {
            logger.warn("POST /admins - Failed to create admin with username: {}", req.getUsername());
            response.setMessage("Could not register admin!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

        } else {
            User admin = account.getUser();
            response.setId(admin.getId());
            response.setUsername(account.getUsername());
            response.setRole(account.getRole());
            response.setFirstname(admin.getFirstname());
            response.setLastname(admin.getLastname());
            response.setDateOfBirth(admin.getDateOfBirth());
            logger.info("POST /admins - Successfully created admin with ID: {}", admin.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
    }

    /**
     * Registers a new physician.
     *
     * @param req request data for physician creation
     * @return response with physician details or error
     */
    @PostMapping("/physicians")
    public ResponseEntity<CreatePhysicianResponseDto> createPhysician(
            @RequestBody CreatePhysicianRequestDto req) {
        logger.info("POST /admins/physicians - Creating new physician with username: {}", req.getUsername());

        Account account = physicianService.createPhysician(req);
        CreatePhysicianResponseDto response = new CreatePhysicianResponseDto();

        if (account == null) {
            logger.warn("POST /admins/physicians - Failed to create physician with username: {}", req.getUsername());
            response.setMessage("Could not register physician!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        User physician = account.getUser();
        response.setId(physician.getId());
        response.setFirstname(physician.getFirstname());
        response.setLastname(physician.getLastname());
        response.setDateOfBirth(physician.getDateOfBirth());
        response.setMessage("Physician created successfully");
        logger.info("POST /admins/physicians - Successfully created physician with ID: {}", physician.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates a physician by ID.
     *
     * @param req updated physician data
     * @param id  ID of the physician to edit
     * @return updated physician or error
     */
    @PatchMapping("/physicians/{id}")
    public ResponseEntity<CreatePhysicianResponseDto> editPhysician(
            @RequestBody CreatePhysicianRequestDto req, @PathVariable("id") Long id) {
        logger.info("PATCH /admins/physicians/{} - Updating physician", id);

        CreatePhysicianResponseDto response = new CreatePhysicianResponseDto();
        Account account = physicianService.editPhysician(id, req);

        if (account == null) {
            logger.warn("PATCH /admins/physicians/{} - Failed to update physician", id);
            response.setMessage("Could not edit physician by id or the username has already been taken!");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        User physician = account.getUser();
        response.setId(physician.getId());
        response.setFirstname(physician.getFirstname());
        response.setLastname(physician.getLastname());
        response.setDateOfBirth(physician.getDateOfBirth());
        response.setMessage("Physician updated successfully");
        logger.info("PATCH /admins/physicians/{} - Successfully updated physician", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves a physician by ID.
     *
     * @param physicianId ID of the physician
     * @return physician data or not found
     */
    @GetMapping("/physicians/{id}")
    public ResponseEntity<CreatePhysicianResponseDto> getPhysician(
            @PathVariable("id") Long physicianId) {
        logger.info("GET /admins/physicians/{} - Retrieving physician", physicianId);

        Optional<User> physicianOptional = physicianService.findById(physicianId);

        CreatePhysicianResponseDto res = new CreatePhysicianResponseDto();

        if (physicianOptional.isPresent()) {
            User physician = physicianOptional.get();
            res.setUsername(physician.getAccount().getUsername());
            res.setId(physician.getId());
            res.setFirstname(physician.getFirstname());
            res.setLastname(physician.getLastname());
            res.setDateOfBirth(physician.getDateOfBirth());
            logger.info("GET /admins/physicians/{} - Successfully retrieved physician", physicianId);
            return ResponseEntity.ok(res);
        } else {
            logger.warn("GET /admins/physicians/{} - Physician not found", physicianId);
            res.setMessage("Physician not found.");
            return ResponseEntity.status(404).body(res);
        }
    }

    /**
     * Retrieves a list of all physicians.
     *
     * @return list of all physician response DTOs
     */
    @GetMapping("/physicians")
    public ResponseEntity<List<CreatePhysicianResponseDto>> getAllPhysicians() {
        logger.info("GET /admins/physicians - Retrieving all physicians");

        List<User> physicians = physicianService.findAll();

        List<CreatePhysicianResponseDto> responseList =
                physicians.stream()
                        .map(
                                physician -> {
                                    CreatePhysicianResponseDto dto = new CreatePhysicianResponseDto();
                                    dto.setUsername(physician.getAccount().getUsername());
                                    dto.setId(physician.getId());
                                    dto.setFirstname(physician.getFirstname());
                                    dto.setLastname(physician.getLastname());
                                    dto.setDateOfBirth(physician.getDateOfBirth());
                                    return dto;
                                })
                        .toList();

        logger.info("GET /admins/physicians - Successfully retrieved {} physicians", responseList.size());
        return ResponseEntity.ok(responseList);
    }

    /**
     * Deletes a physician and their associated account.
     *
     * @param physicianId ID of the physician
     * @return success or not found message
     */
    @DeleteMapping("/physicians/{id}")
    public ResponseEntity<String> deletePhysician(@PathVariable("id") Long physicianId) {
        logger.info("DELETE /admins/physicians/{} - Deleting physician", physicianId);

        boolean deleted = physicianService.deletePhysicianById(physicianId);

        if (deleted) {
            logger.info("DELETE /admins/physicians/{} - Successfully deleted physician", physicianId);
            return ResponseEntity.ok("Physician and associated account deleted successfully.");
        } else {
            logger.warn("DELETE /admins/physicians/{} - Physician not found for deletion", physicianId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Physician not found.");
        }
    }

    /**
     * Registers a new device.
     *
     * @param req device creation request
     * @return device details or error
     */
    @PostMapping("/devices")
    public ResponseEntity<CreateDeviceResponseDto> createDevice(
            @RequestBody CreateDeviceRequestDto req) {
        logger.info("POST /admins/devices - Creating new device with username: {}", req.getUsername());

        Account account = deviceService.createDevice(req);
        CreateDeviceResponseDto response = new CreateDeviceResponseDto();

        if (account == null) {
            logger.warn("POST /admins/devices - Failed to create device with username: {}", req.getUsername());
            response.setMessage("Could not create device!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Device device = account.getDevice();
        response.setId(device.getId());
        response.setStatus(device.getStatus());
        response.setMessage("Device created successfully");
        response.setDescription(device.getDescription());
        logger.info("POST /admins/devices - Successfully created device with ID: {}", device.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates a device by ID.
     *
     * @param req updated device data
     * @param id  ID of the device to edit
     * @return updated device or error
     */

    @PatchMapping("/devices/{id}")
    public ResponseEntity<CreateDeviceResponseDto> editDevice(
            @RequestBody CreateDeviceRequestDto req, @PathVariable("id") Long id) {
        logger.info("PATCH /admins/devices/{} - Updating device", id);

        CreateDeviceResponseDto response = new CreateDeviceResponseDto();
        Account account = deviceService.editDevice(id, req);

        if (account == null) {
            logger.warn("PATCH /admins/devices/{} - Failed to update device", id);
            response.setMessage(
                    "Could not edit find device by id or the username has already been taken!");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Device device = account.getDevice();
        response.setId(device.getId());
        response.setStatus(device.getStatus());
        response.setMessage("Device updated successfully");
        response.setDescription(device.getDescription());
        logger.info("PATCH /admins/devices/{} - Successfully updated device", id);
        return ResponseEntity.ok(response);
    }
}
