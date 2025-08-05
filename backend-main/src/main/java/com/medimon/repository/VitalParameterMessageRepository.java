package com.medimon.repository;

import com.medimon.entity.Patient;
import com.medimon.entity.Threshold;
import com.medimon.entity.VitalParameterMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for {@link VitalParameterMessage} entities.
 */
@Repository
public interface VitalParameterMessageRepository extends JpaRepository<VitalParameterMessage, Long> {

    /**
     * Finds all vital parameter message sent by a specific client.
     *
     * @param id the id of the client (= device)
     * @return a list of  {@link VitalParameterMessage}
     */
    List<VitalParameterMessage> findByClientId(String id);
}