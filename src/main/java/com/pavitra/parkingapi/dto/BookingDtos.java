package com.pavitra.parkingapi.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class BookingDtos {

    public record BookingRequest(
            @NotNull Long slotId,
            @NotNull @Future(message = "Start time must be in the future") LocalDateTime startTime,
            @NotNull LocalDateTime endTime
    ) {}

    public record BookingResponse(
            Long id,
            Long slotId,
            String slotNumber,
            String parkingLotName,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String status
    ) {}
}
