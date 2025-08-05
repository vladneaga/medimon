package com.medimon.service;

import com.medimon.constants.ParameterType;
import com.medimon.dto.request.CreatePatientRequestDto;
import com.medimon.entity.Patient;
import com.medimon.entity.Threshold;
import com.medimon.entity.VitalParameter;
import com.medimon.repository.PatientRepository;
import com.medimon.repository.ThresholdRepository;
import com.medimon.repository.VitalParameterRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class responsible for managing patient.
 * This includes creating, retrieving, updating, and deleting patient details,
 * as well as initializing their default vital parameter thresholds.
 */
@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final VitalParameterRepository vitalParameterRepository;
    private final ThresholdService thresholdService;
    private final ThresholdRepository thresholdRepository;

    @Autowired
    public PatientService(PatientRepository patientRepository, VitalParameterRepository vitalParameterRepository, ThresholdService thresholdService, ThresholdRepository thresholdRepository) {
        this.patientRepository = patientRepository;
        this.vitalParameterRepository = vitalParameterRepository;
        this.thresholdService = thresholdService;
        this.thresholdRepository = thresholdRepository;
    }

    /**
     * Retrieves a list of all patients.
     *
     * @return a list of all {@link Patient} entities.
     */
    @Transactional(readOnly = true)
    public List<Patient> getPatients() {
        return patientRepository.findAll();
    }

    /**
     * Deletes a patient by their id.
     *
     * @param patientId The id of the patient to delete.
     * @return {@code true} if the patient was successfully deleted, {@code false} otherwise.
     */
    @Transactional
    public boolean deletePatientById(Long patientId) {
        if (patientRepository.existsById(patientId)) {
            patientRepository.deleteById(patientId);
            return true;
        }
        return false;
    }

    /**
     * Creates a new patient and initializes their vital parameter thresholds with default values.
     *
     * @param dto The {@link CreatePatientRequestDto} containing the patient's details.
     * @return The created and saved {@link Patient} entity
     */
    @Transactional
    public Patient createPatient(CreatePatientRequestDto dto) {
        if (dto.getFirstname() == null
                || dto.getLastname() == null
                || dto.getDateOfBirth() == null
                || dto.getAdmissionDate() == null) {
            return null;
        }

        Patient patient = new Patient();
        patient.setFirstname(dto.getFirstname());
        patient.setLastname(dto.getLastname());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setAdmissionDate(dto.getAdmissionDate());

        Patient savedPatient = patientRepository.save(patient);

        for (ParameterType type : ParameterType.values()) {
            VitalParameter vitalParameter = vitalParameterRepository.findByParameterType(type);
            if (vitalParameter != null) {
                Threshold threshold = new Threshold();
                threshold.setPatient(savedPatient);
                threshold.setVitalParameter(vitalParameter);
                threshold.setMinValue(thresholdService.getDefaultMinValue(type));
                threshold.setMaxValue(thresholdService.getDefaultMaxValue(type));
                threshold.setDefault(true);

                Threshold savedThreshold = thresholdRepository.save(threshold);

                savedPatient.getThresholds().add(savedThreshold);
            }
        }
        return savedPatient;
    }

    /**
     * Retrieves a patient by their id.
     *
     * @param patientId the id of the patient to retrieve.
     * @return An {@link Optional} containing the {@link Patient} if found, or empty otherwise.
     */
    @Transactional(readOnly = true)
    public Optional<Patient> getPatient(Long patientId) {
        return patientRepository.findById(patientId);
    }

    /**
     * Edits the information of a specific patient.
     *
     * @param id  the id of the patient to be edited
     * @param dto the dto containing the details to be edited
     * @return the edited {@link Patient}
     */
    @Transactional
    public Patient editPatient(Long id, CreatePatientRequestDto dto) {
        Optional<Patient> optionalPatient = patientRepository.findById(id);
        if (optionalPatient.isEmpty()) {
            return null;
        }

        Patient patient = optionalPatient.get();

        if (dto.getFirstname() != null) {
            patient.setFirstname(dto.getFirstname());
        }
        if (dto.getLastname() != null) {
            patient.setLastname(dto.getLastname());
        }
        if (dto.getAdmissionDate() != null) {
            patient.setAdmissionDate(dto.getAdmissionDate());
        }
        if (dto.getDateOfBirth() != null) {
            patient.setDateOfBirth(dto.getDateOfBirth());
        }

        return patientRepository.save(patient);
    }
}
