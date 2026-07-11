package com.pavitra.parkingapi.service;

import com.pavitra.parkingapi.dto.LotDtos.*;
import com.pavitra.parkingapi.entity.ParkingLot;
import com.pavitra.parkingapi.entity.Slot;
import com.pavitra.parkingapi.exception.ResourceNotFoundException;
import com.pavitra.parkingapi.repository.ParkingLotRepository;
import com.pavitra.parkingapi.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LotService {

    private final ParkingLotRepository lotRepository;
    private final SlotRepository slotRepository;

    public LotResponse createLot(CreateLotRequest request) {
        ParkingLot lot = ParkingLot.builder()
                .name(request.name())
                .location(request.location())
                .build();
        lotRepository.save(lot);
        return toResponse(lot);
    }

    public LotResponse addSlot(Long lotId, CreateSlotRequest request) {
        ParkingLot lot = lotRepository.findById(lotId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found with id: " + lotId));

        Slot slot = Slot.builder()
                .slotNumber(request.slotNumber())
                .vehicleType(request.vehicleType())
                .parkingLot(lot)
                .build();

        slotRepository.save(slot);
        lot.getSlots().add(slot);
        return toResponse(lot);
    }

    public List<LotResponse> getAllLots() {
        return lotRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<SlotResponse> getSlotsForLot(Long lotId) {
        if (!lotRepository.existsById(lotId)) {
            throw new ResourceNotFoundException("Parking lot not found with id: " + lotId);
        }
        return slotRepository.findByParkingLotId(lotId).stream()
                .map(s -> new SlotResponse(s.getId(), s.getSlotNumber(), s.getVehicleType().name()))
                .toList();
    }

    private LotResponse toResponse(ParkingLot lot) {
        List<SlotResponse> slots = lot.getSlots().stream()
                .map(s -> new SlotResponse(s.getId(), s.getSlotNumber(), s.getVehicleType().name()))
                .toList();
        return new LotResponse(lot.getId(), lot.getName(), lot.getLocation(), slots);
    }
}
