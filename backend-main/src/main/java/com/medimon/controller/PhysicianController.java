package com.medimon.controller;

import com.medimon.constants.ParameterType;
import com.medimon.dto.request.ThresholdRequestDto;
import com.medimon.dto.response.ThresholdResponseDto;
import com.medimon.entity.DefaultThreshold;
import com.medimon.entity.Threshold;
import com.medimon.service.ThresholdService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing physician related actions,
 * particularly editing patient specific and default threshold values.
 */
@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/physicians")
public class PhysicianController {
    private static final Logger logger = LoggerFactory.getLogger(PhysicianController.class);

    private final ThresholdService thresholdService;

    @Autowired
    public PhysicianController(ThresholdService thresholdService) {
        this.thresholdService = thresholdService;
    }

    /**
     * Updates the threshold for a specific patient and vital parameter.
     *
     * @param vitalType the vital parameter type to be updated {@link ParameterType}
     * @param patientId the ID of the patient for whom the threshold is being set
     * @return HTTP 200 with updated {@link Threshold} if successful, or HTTP 404 if not found
     */
    @PatchMapping("/{patientId}/threshold/{vitalType}")
    public ResponseEntity<ThresholdResponseDto> editThreshold(
            @RequestBody ThresholdRequestDto req,
            @PathVariable ParameterType vitalType,
            @PathVariable Long patientId) {
        logger.info("PATCH /physicians/{}/threshold/{} - Updating threshold for patient", patientId, vitalType);

        ThresholdResponseDto res = new ThresholdResponseDto();
        Threshold updatedThreshold = thresholdService.updateThreshold(vitalType, patientId, req);
        if (updatedThreshold == null) {
            logger.warn("PATCH /physicians/{}/threshold/{} - Failed to update threshold (not found)", patientId, vitalType);
            return ResponseEntity.notFound().build();
        } else {
            res.setId(updatedThreshold.getId());
            res.setPatientId(updatedThreshold.getPatient().getId());
            res.setMinValue(updatedThreshold.getMinValue());
            res.setMaxValue(updatedThreshold.getMaxValue());
            res.setParameterType(vitalType);
            res.setDefault(updatedThreshold.isDefault());
            logger.info("PATCH /physicians/{}/threshold/{} - Successfully updated threshold", patientId, vitalType);
        }
        return ResponseEntity.ok(res);
    }

    /**
     * Updates the default threshold for a given vital parameter type, used when no patient-specific threshold is set.
     *
     * @param vitalType the vital parameter type to update {@link ParameterType}
     * @return HTTP 200 with updated default {@link Threshold} if successful, or HTTP 404 if not found
     */
    @PatchMapping("/defaultThreshold/{vitalType}")
    public ResponseEntity<ThresholdResponseDto> editDefaultThreshold(
            @RequestBody ThresholdRequestDto req, @PathVariable ParameterType vitalType) {
        logger.info("PATCH /physicians/defaultThreshold/{} - Updating default threshold", vitalType);

        ThresholdResponseDto res = new ThresholdResponseDto();
        DefaultThreshold updatedDefaultThreshold = thresholdService.updateDefaultThreshold(vitalType, req);

        if (updatedDefaultThreshold == null) {
            logger.warn("PATCH /physicians/defaultThreshold/{} - Failed to update default threshold (not found)", vitalType);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
        } else {
            res.setId(updatedDefaultThreshold.getId());
            res.setMinValue(updatedDefaultThreshold.getMinValue());
            res.setMaxValue(updatedDefaultThreshold.getMaxValue());
            res.setParameterType(vitalType);
            res.setDefault(true);
            logger.info("PATCH /physicians/defaultThreshold/{} - Successfully updated default threshold", vitalType);
            return ResponseEntity.ok(res);
        }
    }

    /**
     * Retrieves the current default threshold values for a specific vital parameter type.
     *
     * @param vitalType the vital parameter type to retrieve default thresholds for {@link ParameterType}
     * @return HTTP 200 with {@link ThresholdResponseDto} containing the default min/max values,
     * or HTTP 404 if the vital type is not supported/found in defaults.
     */
    @GetMapping("/defaultThreshold/{vitalType}")
    public ResponseEntity<ThresholdResponseDto> getDefaultThreshold(
            @PathVariable ParameterType vitalType) {
        logger.info("GET /physicians/defaultThreshold/{} - Retrieving default threshold", vitalType);

        DefaultThreshold defaultThreshold = thresholdService.getDefaultThreshold(vitalType);
        if (defaultThreshold == null) {
            logger.warn("Default threshold not found for type {}", vitalType);
            return ResponseEntity.notFound().build();
        }

        ThresholdResponseDto res = new ThresholdResponseDto();
        res.setMinValue(defaultThreshold.getMinValue());
        res.setMaxValue(defaultThreshold.getMaxValue());
        res.setParameterType(vitalType);
        res.setDefault(true);

        logger.info("GET /physicians/defaultThreshold/{} - Successfully retrieved default threshold (min: {}, max: {})",
                vitalType, defaultThreshold.getMinValue(), defaultThreshold.getMaxValue());
        return ResponseEntity.ok(res);
    }

    /**
     * Resets all threshold values for a given patient to the predefined default values.
     * Thresholds marked as custom will be overridden and marked as default again.
     *
     * @param patientId the ID of the patient whose thresholds should be reset
     * @return {@link ResponseEntity} with status 200 (OK) and a confirmation message if successful,
     * or status 404 (NOT FOUND) if the patient does not exist
     */
    @PatchMapping("/{patientId}/thresholds/reset")
    public ResponseEntity<String> resetToDefaultThreshold(@PathVariable Long patientId) {
        List<Threshold> updatedThreshold = thresholdService.resetToDefaultThreshold(patientId);

        if (updatedThreshold == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok("Threshold reset to default");
    }
}
