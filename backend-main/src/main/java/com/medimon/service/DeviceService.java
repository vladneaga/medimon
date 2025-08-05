package com.medimon.service;

import com.medimon.constants.DeviceStatus;
import com.medimon.dto.request.CreateDeviceRequestDto;
import com.medimon.entity.*;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.DeviceRepository;
import com.medimon.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;


/**
 * Service class for managing {@link Device}.
 * This includes creating, retrieving, updating, deleting, assigning and reassigning devices.
 */
@Service
@Transactional
public class DeviceService {
    private final DeviceRepository deviceRepository;
    private final PatientRepository patientRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DeviceService(
            DeviceRepository deviceRepository,
            PatientRepository patientRepository,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder) {
        this.deviceRepository = deviceRepository;
        this.patientRepository = patientRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Retrieves a list of all registered devices.
     *
     * @return a list of all {@link Device} entities.
     */
    public List<Device> getDevices() {
        return deviceRepository.findAll();
    }

    /**
     * Retrieves a specific device by its id.
     *
     * @param deviceId the id of the device
     * @return An {@link Optional} containing the {@link Device} if found, or empty otherwise.
     */
    public Optional<Device> getDevice(Long deviceId) {
        return deviceRepository.findById(deviceId);
    }

    /**
     * Deletes an inactive device by its id.
     * An active device cannot be deleted using this method.
     * The associated account of the device is also deleted.
     *
     * @param deviceId The id of the device to delete.
     * @return {@code true} if the inactive device and its account were successfully deleted,
     * {@code false} if the device was not found or if it is an active device.
     */
    public boolean deleteInactiveDeviceById(Long deviceId) {
        Optional<Device> deviceOptional = deviceRepository.findById(deviceId);
        if (deviceOptional.isEmpty()) {
            return false;
        }
        Device device = deviceOptional.get();
        if (device.getStatus().equals(DeviceStatus.ACTIVE)) {
            return false;
        }
        Account account = device.getAccount();
        accountRepository.delete(account);
        return true;
    }

    /**
     * Retrieves the device assigned to a specific patient.
     *
     * @param patientId The id of the patient.
     * @return The {@link Device} assigned to the patient if found, or {@code null} if the patient
     * is not found or has no assigned device.
     */
    public Device getDeviceForPatientId(Long patientId) {
        Optional<Patient> patientOptional = patientRepository.findById(patientId);
        if (patientOptional.isEmpty()) return null;

        return patientOptional.get().getDevice();
    }

    /**
     * Creates a new device.
     *
     * @param dto the {@link CreateDeviceRequestDto} containing the device's information.
     * @return The created and saved {@link Account} entity if successful, or {@code null} if
     * required fields are missing or the username already exists.
     */
    public Account createDevice(CreateDeviceRequestDto dto) {

        if (dto.getUsername() == null) {
            return null;
        }
        var s = accountRepository.findByUsername(dto.getUsername()).isPresent();

        if (accountRepository.findByUsername(dto.getUsername()).isPresent()) {
            return null;
        }

        Device device = new Device();
        device.setStatus(
                dto.getStatus() != null && dto.getStatus().trim().toLowerCase().equals("active")
                        ? DeviceStatus.ACTIVE
                        : DeviceStatus.INACTIVE);

        device.setDescription(dto.getDescription());

        // Create Account
        Account account = new Account();
        account.setUsername(dto.getUsername());
        account.setPassword(passwordEncoder.encode("device" + dto.getUsername()));
        account.setCreationDate(new Date());
        account.setRole("ROLE_DEVICE");

        // Set bidirectional links
        account.setDevice(device);
        device.setAccount(account);
        return accountRepository.save(account);
    }

    /**
     * Edits the details of an existing device.
     *
     * @param deviceId The id of the device to edit.
     * @param dto      The {@link CreateDeviceRequestDto} containing the updated device details.
     * @return The updated and saved {@link Account} entity of the device if successful,
     * or {@code null} if the device is not found.
     */
    public Account editDevice(Long deviceId, CreateDeviceRequestDto dto) {
        Optional<Device> optionalDevice = deviceRepository.findById(deviceId);
        if (optionalDevice.isEmpty()) {
            return null;
        }
        Device device = optionalDevice.get();
        if (dto.getUsername() != null) {
            if (!device.getAccount().getUsername().equals(dto.getUsername())
                    && accountRepository.findByUsername(dto.getUsername()).isPresent()) {
                return null;
            }
        }

        if (dto.getStatus() != null) {
            device.setStatus(
                    "active".equalsIgnoreCase(dto.getStatus()) ? DeviceStatus.ACTIVE : DeviceStatus.INACTIVE);
        }

        if(dto.getDescription() != null){
            device.setDescription(dto.getDescription());
        }

        Account account = device.getAccount();
        account.setUsername(dto.getUsername());
        account.setPassword(passwordEncoder.encode("device" + dto.getUsername()));

        return accountRepository.save(account);
    }

    /**
     * Retrieves a list of all active devices.
     *
     * @return a list of active {@link Device} entities.
     */
    public List<Device> getActiveDevices() {
        return deviceRepository.findByStatus(DeviceStatus.ACTIVE);
    }

    /**
     * Retrieves a list of all inactive devices.
     *
     * @return a list of inactive {@link Device} entities.
     */
    public List<Device> getInactiveDevices() {
        return deviceRepository.findByStatus(DeviceStatus.INACTIVE);
    }

    /**
     * Assigns a device to a patient.
     *
     * @param patientId The id of the patient to assign the device to.
     * @param deviceId  The id of the device to be assigned.
     * @return {@code true} if the device was successfully assigned, {@code false} if either
     * the patient or the device was not found.
     */
    public boolean assignDevice(Long patientId, Long deviceId) {
        Optional<Patient> patientOptional = patientRepository.findById(patientId);
        Optional<Device> deviceOptional = deviceRepository.findById(deviceId);

        if (patientOptional.isEmpty() || deviceOptional.isEmpty()) {
            return false;
        }

        Patient patient = patientOptional.get();
        Device device = deviceOptional.get();

        // if the device is already assigned, unassign it first and flush the change
        Patient oldPatient = device.getPatient();
        if (oldPatient != null) {
            oldPatient.setDevice(null);
            device.setPatient(null);
            patientRepository.save(oldPatient);
            patientRepository.flush();
        }

        // if this patient already had another device, unassign it
        Device oldDevice = patient.getDevice();
        if (oldDevice != null) {
            oldDevice.setPatient(null);
            patient.setDevice(null);
            deviceRepository.save(oldDevice);
            deviceRepository.flush();
        }

        patient.setDevice(device);
        device.setPatient(patient);
        patientRepository.save(patient);

        return true;
    }

    /**
     * Unassign a device from its assigned patient.
     *
     * @param deviceId The id of the device to be released.
     * @return {@code true} if the device was successfully released, {@code false} if the device
     * was not found.
     */
    public boolean releaseDevice(Long deviceId) {
        Optional<Device> deviceOptional = deviceRepository.findById(deviceId);
        if (deviceOptional.isEmpty()) {
            return false;
        }

        Device device = deviceOptional.get();
        Patient patient = device.getPatient();

        if (patient != null) {
            patient.setDevice(null);
            device.setPatient(null);

            // cascade
            patientRepository.save(patient);
        }
        return true;
    }
}
