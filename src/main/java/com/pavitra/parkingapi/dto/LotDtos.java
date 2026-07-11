package com.pavitra.parkingapi.dto;

import com.pavitra.parkingapi.entity.Slot;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class LotDtos {

    public record CreateLotRequest(
            @NotBlank String name,
            @NotBlank String location
    ) {}

    public record CreateSlotRequest(
            @NotBlank String slotNumber,
            @NotNull Slot.VehicleType vehicleType
    ) {}

    public record LotResponse(
            Long id,
            String name,
            String location,
            List<SlotResponse> slots
    ) {}

    public record SlotResponse(
            Long id,
            String slotNumber,
            String vehicleType
    ) {}
}
