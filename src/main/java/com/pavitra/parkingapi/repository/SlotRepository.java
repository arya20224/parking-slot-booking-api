package com.pavitra.parkingapi.repository;

import com.pavitra.parkingapi.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SlotRepository extends JpaRepository<Slot, Long> {
    List<Slot> findByParkingLotId(Long lotId);
}
