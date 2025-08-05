package com.medimon.controller;

import com.medimon.dto.request.CreatePatientRequestDto;
import com.medimon.dto.response.CreatePatientResponseDto;
import com.medimon.dto.response.ThresholdResponseDto;
import com.medimon.entity.Patient;
import com.medimon.entity.Threshold;
import com.medimon.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
 * REST controller for managing patients, including creation, list, update, and deletion.
 */
@RestController
@RequestMapping("/patients")
public class PatientController {
    private static final Logger logger = LoggerFactory.getLogger(PatientController.class);

    private final PatientService patientService;

    @Autowired
    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    /**
     * Retrieves a list of all registered patients.
     *
     * @return HTTP response with a list of {@link CreatePatientResponseDto}
     */
    @GetMapping
    public ResponseEntity<List<CreatePatientResponseDto>> getAllPatients() {
        logger.info("GET /patients - Retrieving all patients");

        List<Patient> patients = patientService.getPatients();

        List<CreatePatientResponseDto> responseList =
                patients.stream()
                        .map(
                                patient -> {
                                    CreatePatientResponseDto dto = new CreatePatientResponseDto();
                                    dto.setId(patient.getId());
                                    dto.setFirstname(patient.getFirstname());
                                    dto.setLastname(patient.getLastname());
                                    dto.setAdmissionDate(patient.getAdmissionDate());
                                    dto.setDateOfBirth(patient.getDateOfBirth());
                                    if (patient.getDevice() != null) dto.setDeviceId(patient.getDevice().getId());

                                    dto.setThresholds(mapThresholdEntitiesToDtos(patient.getThresholds(), patient.getId()));

                                    return dto;
                                })
                        .toList();

        logger.info("GET /patients - Successfully retrieved {} patients", responseList.size());
        return ResponseEntity.ok(responseList);
    }

    /**
     * Retrieves a single patient by ID.
     *
     * @param patientId the ID of the patient
     * @return HTTP response with the patient information or an error message
     */

    @GetMapping("/{id}")
    public ResponseEntity<CreatePatientResponseDto> getPatient(@PathVariable("id") Long patientId) {
        logger.info("GET /patients/{} - Retrieving patient", patientId);

        Optional<Patient> patientOptional = patientService.getPatient(patientId);
        CreatePatientResponseDto res = new CreatePatientResponseDto();

        if (patientOptional.isPresent()) {
            Patient patient = patientOptional.get();
            res.setId(patient.getId());
            res.setFirstname(patient.getFirstname());
            res.setLastname(patient.getLastname());
            res.setAdmissionDate(patient.getAdmissionDate());
            res.setDateOfBirth(patient.getDateOfBirth());
            if (patient.getDevice() != null) res.setDeviceId(patient.getDevice().getId());

            res.setThresholds(mapThresholdEntitiesToDtos(patient.getThresholds(), patient.getId()));

            logger.info("GET /patients/{} - Successfully retrieved patient", patientId);
            return ResponseEntity.ok(res);
        } else {
            logger.warn("GET /patients/{} - Patient not found", patientId);
            res.setMessage("Patient not found.");
            return ResponseEntity.status(404).body(res);
        }
    }

    /**
     * Edits an existing patient by ID.
     *
     * @param req the request body with updated patient data
     * @param id  the ID of the patient to be edited
     * @return HTTP response with updated patient data or an error message
     */
    @PatchMapping("/{id}")
    public ResponseEntity<CreatePatientResponseDto> editPatient(
            @RequestBody CreatePatientRequestDto req, @PathVariable("id") Long id) {
        logger.info("PATCH /patients/{} - Updating patient", id);

        CreatePatientResponseDto res = new CreatePatientResponseDto();
        Patient patient = patientService.editPatient(id, req);


        if (patient == null) {
            logger.warn("PATCH /patients/{} - Failed to update patient (not found)", id);
            res.setMessage("Could not edit patient by id (not found).");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
        } else {
            Optional<Patient> updatedPatientOptional = patientService.getPatient(id);
            if (updatedPatientOptional.isPresent()) {
                Patient updatedPatient = updatedPatientOptional.get();
                res.setId(updatedPatient.getId());
                res.setFirstname(updatedPatient.getFirstname());
                res.setLastname(updatedPatient.getLastname());
                res.setAdmissionDate(updatedPatient.getAdmissionDate());
                res.setDateOfBirth(updatedPatient.getDateOfBirth());
                if (updatedPatient.getDevice() != null) res.setDeviceId(updatedPatient.getDevice().getId());

                res.setThresholds(mapThresholdEntitiesToDtos(updatedPatient.getThresholds(), updatedPatient.getId()));

                res.setMessage("Patient updated successfully.");
                logger.info("PATCH /patients/{} - Successfully updated patient", id);
                return ResponseEntity.ok(res);
            } else {
                logger.error("PATCH /patients/{} - Patient updated but could not retrieve full details", id);
                res.setMessage("Patient updated, but could not retrieve full details.");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
            }
        }
    }

    /**
     * Creates a new patient.
     *
     * @param req the request body containing patient information
     * @return HTTP response with the created patient data or an error message
     */
    @PostMapping
    public ResponseEntity<CreatePatientResponseDto> createPatient(
            @RequestBody CreatePatientRequestDto req) {
        logger.info("POST /patients - Creating new patient: {} {}", req.getFirstname(), req.getLastname());

        CreatePatientResponseDto res = new CreatePatientResponseDto();
        Patient patient = patientService.createPatient(req);

        if (patient == null) {
            logger.warn("POST /patients - Failed to create patient: {} {} (missing required fields)", req.getFirstname(), req.getLastname());
            res.setMessage("Could not register patient. Missing required fields.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
        } else {
            res.setId(patient.getId());
            res.setFirstname(patient.getFirstname());
            res.setLastname(patient.getLastname());
            res.setAdmissionDate(patient.getAdmissionDate());
            res.setDateOfBirth(patient.getDateOfBirth());
            if (patient.getDevice() != null) res.setDeviceId(patient.getDevice().getId());

            res.setThresholds(mapThresholdEntitiesToDtos(patient.getThresholds(), patient.getId()));

            res.setMessage("Patient registered successfully.");
            logger.info("POST /patients - Successfully created patient with ID: {}", patient.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(res);
        }
    }

    /**
     * Deletes a patient by ID.
     *
     * @param patientId the ID of the patient to delete
     * @return HTTP response indicating success or failure
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(@PathVariable("id") Long patientId) {
        logger.info("DELETE /patients/{} - Deleting patient", patientId);

        boolean deleted = patientService.deletePatientById(patientId);

        if (deleted) {
            logger.info("DELETE /patients/{} - Successfully deleted patient", patientId);
            return ResponseEntity.ok("Patient deleted successfully.");
        } else {
            logger.warn("DELETE /patients/{} - Patient not found for deletion", patientId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Patient not found.");
        }
    }

    /**
     * Helper method to map a list of Threshold entities to a list of {@link ThresholdResponseDto}.
     * Needed to convert the List<Threshold> in {@link Patient} to List<ThresholdResponseDto> in {@link ThresholdResponseDto}.
     *
     * @param thresholds The list of {@link Threshold} entities.
     * @param patientId  The ID of the associated patient (for thresholdDto.setPatientId).
     * @return A list of {@link ThresholdResponseDto}.
     */
    private List<ThresholdResponseDto> mapThresholdEntitiesToDtos(List<Threshold> thresholds, Long patientId) {
        // if the list of thresholds is null or empty, return an empty immutable list.
        if (thresholds == null || thresholds.isEmpty()) {
            return List.of();
        }
        // stream the list of Threshold entities
        // stream = sequence of elements supporting sequential and parallel aggregate operations.
        return thresholds.stream()
                // For each Threshold entity in the stream, apply a mapping function.
                .map(threshold -> {
                    // create new ThresholdResponseDto & set the all variables
                    ThresholdResponseDto thresholdDto = new ThresholdResponseDto();
                    thresholdDto.setId(threshold.getId());
                    thresholdDto.setPatientId(patientId);
                    thresholdDto.setMinValue(threshold.getMinValue());
                    thresholdDto.setMaxValue(threshold.getMaxValue());
                    thresholdDto.setDefault(threshold.isDefault());
                    // set the parameter type if it is not null
                    if (threshold.getVitalParameter() != null) {
                        thresholdDto.setParameterType(threshold.getVitalParameter().getParameterType());
                    }
                    return thresholdDto;

                })
                // collect all  mapped ThresholdResponseDto objects into a list.
                .collect(Collectors.toList());
    }
}
