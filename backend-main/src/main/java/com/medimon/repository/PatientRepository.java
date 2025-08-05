package com.medimon.repository;

import com.medimon.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for {@link Patient} entities. Inherits common CRUD operations from {@link
 * PatientRepository}.
 */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
}
