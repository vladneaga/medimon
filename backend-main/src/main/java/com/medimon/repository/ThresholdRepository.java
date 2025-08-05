package com.medimon.repository;

import com.medimon.entity.Threshold;
import com.medimon.entity.VitalParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for accessing and managing {@link Threshold} entities in the database.
 * Extends {@link JpaRepository} to provide basic CRUD operations.
 */
@Repository
public interface ThresholdRepository extends JpaRepository<Threshold, Long> {

    /**
     * Finds a threshold for a specific patient and vital parameter.
     *
     * @param patientId      the ID of the patient
     * @param vitalParameter the vital parameter associated with the threshold
     * @return the {@link Threshold} entity if found
     */
    Threshold findByPatientIdAndVitalParameter(Long patientId, VitalParameter vitalParameter);

    /**
     * Finds threshold values for a specific vital parameter.
     *
     * @param vitalParameter the vital parameter to search for
     * @return the {@link Threshold} entity if found
     */
    List<Threshold> findByVitalParameter(VitalParameter vitalParameter);

    List<Threshold> findByPatientId(Long patientId);

}
