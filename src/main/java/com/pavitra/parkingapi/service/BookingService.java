package com.pavitra.parkingapi.service;

import com.pavitra.parkingapi.dto.BookingDtos.*;
import com.pavitra.parkingapi.entity.Booking;
import com.pavitra.parkingapi.entity.Slot;
import com.pavitra.parkingapi.entity.User;
import com.pavitra.parkingapi.exception.ResourceNotFoundException;
import com.pavitra.parkingapi.exception.SlotUnavailableException;
import com.pavitra.parkingapi.repository.BookingRepository;
import com.pavitra.parkingapi.repository.SlotRepository;
import com.pavitra.parkingapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SlotRepository slotRepository;
    private final UserRepository userRepository;

    /**
     * THIS METHOD IS THE WHOLE POINT OF THE PROJECT.
     *
     * @Transactional matters here for a specific reason: the
     * PESSIMISTIC_WRITE lock in the repository query only holds for the
     * duration of a transaction. Without @Transactional, the lock would be
     * acquired and released before we ever get to save the new booking —
     * which defeats the purpose. With it, the lock is held from the moment
     * we check for overlaps until the moment we save the new booking, so no
     * other request can slip in between "check" and "save".
     *
     * Sequence when two users try to book the same slot/time at once:
     *   1. Request A acquires the lock, checks for overlaps, finds none.
     *   2. Request B tries to acquire the lock too, but has to WAIT
     *      (it's the same slot row) — it does not proceed yet.
     *   3. Request A saves its booking, transaction commits, lock released.
     *   4. Request B now acquires the lock, checks for overlaps —
     *      finds Request A's new booking — throws SlotUnavailableException.
     * This is what actually prevents double-booking, not just the query logic.
     */
    @Transactional
    public BookingResponse bookSlot(BookingRequest request, Authentication authentication) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Slot slot = slotRepository.findById(request.slotId())
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + request.slotId()));

        List<Booking> overlaps = bookingRepository.findOverlappingBookings(
                slot.getId(), request.startTime(), request.endTime(), Booking.BookingStatus.ACTIVE
        );

        if (!overlaps.isEmpty()) {
            throw new SlotUnavailableException(
                    "Slot " + slot.getSlotNumber() + " is already booked for an overlapping time window"
            );
        }

        Booking booking = Booking.builder()
                .user(user)
                .slot(slot)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(Booking.BookingStatus.ACTIVE)
                .build();

        bookingRepository.save(booking);
        return toResponse(booking);
    }

    public List<BookingResponse> getMyBookings(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return bookingRepository.findByUserId(user.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public void cancelBooking(Long bookingId, Authentication authentication) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        // Ownership check: a user can only cancel their OWN booking.
        // This is enforced here in the service layer, not just by role —
        // being logged in as a USER isn't enough, it must be YOUR booking.
        if (!booking.getUser().getEmail().equals(authentication.getName())) {
            throw new IllegalArgumentException("You can only cancel your own bookings");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream().map(this::toResponse).toList();
    }

    private BookingResponse toResponse(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getSlot().getId(),
                b.getSlot().getSlotNumber(),
                b.getSlot().getParkingLot().getName(),
                b.getStartTime(),
                b.getEndTime(),
                b.getStatus().name()
        );
    }
}
