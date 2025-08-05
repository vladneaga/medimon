package com.medimon.repository;

import com.medimon.constants.ParameterType;
import com.medimon.entity.DefaultThreshold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing and managing {@link DefaultThreshold} entities in the database.
 * Extends {@link JpaRepository} to provide basic CRUD operations.
 */
@Repository
public interface DefaultThresholdRepository extends JpaRepository<DefaultThreshold, Long> {

    /**
     * Retrieves the {@link DefaultThreshold} associated with the given {@link ParameterType}.
     *
     * @param parameterType the parameter type {@link ParameterType}
     * @return the matching DefaultThreshold, or {@code null} if not found
     */
    DefaultThreshold findByParameterType(ParameterType parameterType);

    /**
     * Deletes the {@link DefaultThreshold} associated with the given {@link ParameterType}.
     *
     * @param parameterType the parameter type {@link ParameterType}
     */
    void deleteByParameterType(ParameterType parameterType);

}
