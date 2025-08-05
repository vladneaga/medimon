package com.medimon.repository;

import com.medimon.constants.ParameterType;
import com.medimon.entity.VitalParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link VitalParameter} entities.
 * Extends {@link JpaRepository} to provide standard CRUD operations.
 */
@Repository
public interface VitalParameterRepository extends JpaRepository<VitalParameter, Long> {

    /**
     * Finds a {@link VitalParameter} by its {@link ParameterType}.
     *
     * @param parameterType the parameter type {@link ParameterType}
     * @return the {@link VitalParameter} matching the given type
     */
    VitalParameter findByParameterType(ParameterType parameterType);

}
