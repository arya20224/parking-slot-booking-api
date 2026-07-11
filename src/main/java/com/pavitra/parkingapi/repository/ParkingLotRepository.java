package com.pavitra.parkingapi.repository;

import com.pavitra.parkingapi.entity.ParkingLot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {
}
