package com.medimon.service;

import com.medimon.constants.ParameterType;
import com.medimon.dto.request.ThresholdRequestDto;
import com.medimon.entity.DefaultThreshold;
import com.medimon.entity.Threshold;
import com.medimon.entity.VitalParameter;
import com.medimon.repository.DefaultThresholdRepository;
import com.medimon.repository.PatientRepository;
import com.medimon.repository.ThresholdRepository;
import com.medimon.repository.VitalParameterRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing {@link Threshold} entities, including updates to individual and default threshold values.
 */
@Service
public class ThresholdService {
    @Autowired
    private final ThresholdRepository thresholdRepository;
    private final PatientRepository patientRepository;
    private final VitalParameterRepository vitalParameterRepository;
    private final DefaultThresholdRepository defaultThresholdRepository;


    @Autowired
    public ThresholdService(ThresholdRepository thresholdRepository,
                            PatientRepository patientRepository,
                            VitalParameterRepository vitalParameterRepository,
                            DefaultThresholdRepository defaultThresholdRepository) {
        this.thresholdRepository = thresholdRepository;
        this.patientRepository = patientRepository;
        this.vitalParameterRepository = vitalParameterRepository;
        this.defaultThresholdRepository = defaultThresholdRepository;
    }

    /**
     * Initializes the default minimum and maximum threshold values for each {@link ParameterType}.
     * These values are stored in maps and are used when creating new patient thresholds
     * or as a fallback if no specific threshold is set.
     */
    private void initializeDefaultThreshold() {
        for (ParameterType parameterType : ParameterType.values()) {
            DefaultThreshold defaultThreshold = null;
            switch (parameterType) {
                case PULSE:
                    defaultThreshold = new DefaultThreshold(ParameterType.PULSE, 60, 120);
                    break;
                case TEMPERATURE:
                    defaultThreshold = new DefaultThreshold(ParameterType.TEMPERATURE, 34, 38);
                    break;
                case OXIMETRY:
                    defaultThreshold = new DefaultThreshold(ParameterType.OXIMETRY, 90, 100);
            }

            if (defaultThreshold != null) {
                defaultThresholdRepository.save(defaultThreshold);
            }
        }
    }

    /**
     * Initializes vital parameters in the database if they do not already exist.
     * This method is executed automatically after all dependencies have been injected.
     * It ensures that standard vital parameter types are available for use.
     */
    @PostConstruct
    @Transactional
    public void initVitalParameters() {
        if (vitalParameterRepository.findByParameterType(ParameterType.PULSE) == null) {
            vitalParameterRepository.save(new VitalParameter(ParameterType.PULSE));
        }
        if (vitalParameterRepository.findByParameterType(ParameterType.TEMPERATURE) == null) {
            vitalParameterRepository.save(new VitalParameter(ParameterType.TEMPERATURE));
        }
        if (vitalParameterRepository.findByParameterType(ParameterType.OXIMETRY) == null) {
            vitalParameterRepository.save(new VitalParameter(ParameterType.OXIMETRY));
        }
        initializeDefaultThreshold();
    }

    /**
     * Updates the threshold values for a specific patient and vital parameter type.
     *
     * @param vitalType the type of the vital parameter {@link ParameterType}
     * @param patientId the ID of the patient whose threshold is to be updated
     * @return the updated {@link Threshold}, or {@code null} if the patient or vital parameter does not exist
     */
    @Transactional
    public Threshold updateThreshold(ParameterType vitalType, Long patientId, ThresholdRequestDto req) {
        if (!patientRepository.existsById(patientId)) {
            return null;
        }

        // get the corresponding vital parameter of the given type
        VitalParameter vitalParameter = vitalParameterRepository.findByParameterType(vitalType);
        if (vitalParameter == null) {
            return null;
        }

        // get the corresponding threshold of the given patient and vital parameter
        Threshold threshold = thresholdRepository.findByPatientIdAndVitalParameter(patientId, vitalParameter);
        if (threshold == null) {
            return null;
        }

        if (req.getMinValue() > 0 && req.getMaxValue() > 0) {
            threshold.setMinValue(req.getMinValue());
            threshold.setMaxValue(req.getMaxValue());
            threshold.setDefault(false);
        } else {
            return null;
        }

        return thresholdRepository.save(threshold);
    }

    /**
     * Updates the default threshold values for a specific vital parameter type.
     *
     * @param vitalType the type of the vital parameter {@link ParameterType}
     * @return the updated default {@link Threshold}, or {@code null} if the vital parameter does not exist
     */
    @Transactional
    public DefaultThreshold updateDefaultThreshold(ParameterType vitalType, ThresholdRequestDto req) {
        DefaultThreshold defaultThreshold = defaultThresholdRepository.findByParameterType(vitalType);

        if (defaultThreshold == null) {
            return null;
        }

        defaultThreshold.setMinValue(req.getMinValue());
        defaultThreshold.setMaxValue(req.getMaxValue());
        defaultThresholdRepository.save(defaultThreshold);


        // get the corresponding vital parameter of the given type
        VitalParameter vitalParameter = vitalParameterRepository.findByParameterType(vitalType);
        if (vitalParameter == null) {
            return null;
        }

        List<Threshold> thresholds = thresholdRepository.findByVitalParameter(vitalParameter);
        List<Threshold> thresholdsToUpdate = new java.util.ArrayList<>();

        for (Threshold threshold : thresholds) {
            if (threshold.isDefault()) {
                threshold.setMinValue(req.getMinValue());
                threshold.setMaxValue(req.getMaxValue());
                thresholdsToUpdate.add(threshold);
            }
        }
        if (!thresholdsToUpdate.isEmpty()) {
            thresholdRepository.saveAll(thresholdsToUpdate);
        }
        // return updated default threshold
        return defaultThreshold;
    }

    /**
     * Retrieves the current default maximum threshold value for a given vital parameter type.
     *
     * @param type The {@link ParameterType} for which to retrieve the default maximum value.
     * @return The default maximum value.
     */
    public double getDefaultMaxValue(ParameterType type) {
        DefaultThreshold defaultThreshold = defaultThresholdRepository.findByParameterType(type);
        if (defaultThreshold != null) {
            return defaultThreshold.getMaxValue();
        } else {
            return 0;
        }
    }

    /**
     * Retrieves the current default minimum threshold value for a given vital parameter type.
     *
     * @param type The {@link ParameterType} for which to retrieve the default minimum value.
     * @return The default minimum value.
     */
    public double getDefaultMinValue(ParameterType type) {
        DefaultThreshold defaultThreshold = defaultThresholdRepository.findByParameterType(type);
        if (defaultThreshold != null) {
            return defaultThreshold.getMinValue();
        } else {
            return 0;
        }
    }

    public List<Threshold> resetToDefaultThreshold(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            return null;
        }

        // get all thresholds for the specific patient
        List<Threshold> thresholds = thresholdRepository.findByPatientId(patientId);

        // for each threshold get corresponding type
        // for each type get the corresponding default value
        for (Threshold threshold : thresholds) {
            ParameterType type = threshold.getVitalParameter().getParameterType();
            DefaultThreshold defaultThreshold = defaultThresholdRepository.findByParameterType(type);

            // set min & max to default values
            // set isDefault true
            if (defaultThreshold != null) {
                threshold.setMinValue(defaultThreshold.getMinValue());
                threshold.setMaxValue(defaultThreshold.getMaxValue());
                threshold.setDefault(true);
            }
        }
        return thresholdRepository.saveAll(thresholds);
    }

    public DefaultThreshold getDefaultThreshold(ParameterType vitalType) {
        return defaultThresholdRepository.findByParameterType(vitalType);
    }
}
