package com.medimon.repository;

import com.medimon.constants.DeviceStatus;
import com.medimon.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for {@link Device} entities.
 */
@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    /**
     * Finds all devices by a given status.
     *
     * @param deviceStatus {@link DeviceStatus}
     * @return list of {@link Device}
     */
    List<Device> findByStatus(DeviceStatus deviceStatus);
}
