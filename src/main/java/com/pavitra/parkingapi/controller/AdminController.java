package com.pavitra.parkingapi.controller;

import com.pavitra.parkingapi.dto.BookingDtos.BookingResponse;
import com.pavitra.parkingapi.dto.LotDtos.*;
import com.pavitra.parkingapi.service.BookingService;
import com.pavitra.parkingapi.service.LotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Every endpoint here is additionally guarded by @PreAuthorize, on top of
 * the "/api/admin/**" -> hasRole("ADMIN") rule already set in SecurityConfig.
 * Belt-and-suspenders: even if the URL pattern rule ever changed, these
 * method-level checks still hold.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final LotService lotService;
    private final BookingService bookingService;

    @PostMapping("/lots")
    public ResponseEntity<LotResponse> createLot(@Valid @RequestBody CreateLotRequest request) {
        return ResponseEntity.ok(lotService.createLot(request));
    }

    @PostMapping("/lots/{id}/slots")
    public ResponseEntity<LotResponse> addSlot(
            @PathVariable Long id,
            @Valid @RequestBody CreateSlotRequest request
    ) {
        return ResponseEntity.ok(lotService.addSlot(id, request));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }
}
