package com.pavitra.parkingapi.controller;

import com.pavitra.parkingapi.dto.BookingDtos.*;
import com.pavitra.parkingapi.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // No @PreAuthorize needed here beyond "authenticated" - SecurityConfig
    // already requires any non-/auth, non-/admin endpoint to be logged in.
    @PostMapping
    public ResponseEntity<BookingResponse> bookSlot(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(bookingService.bookSlot(request, authentication));
    }

    @GetMapping("/me")
    public ResponseEntity<List<BookingResponse>> myBookings(Authentication authentication) {
        return ResponseEntity.ok(bookingService.getMyBookings(authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id, Authentication authentication) {
        bookingService.cancelBooking(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
