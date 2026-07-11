package com.pavitra.parkingapi.repository;

import com.pavitra.parkingapi.entity.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    /**
     * THE CORE OVERLAP-DETECTION QUERY.
     *
     * Two time ranges [startA, endA) and [startB, endB) overlap if and only if:
     *   startA < endB  AND  endA > startB
     *
     * This single condition correctly catches every overlap case: partial
     * overlap on either side, and one range fully containing the other.
     * We only check against bookings with status = ACTIVE, since a
     * cancelled booking should no longer block the slot.
     *
     * @Lock(PESSIMISTIC_WRITE) tells Hibernate to issue "SELECT ... FOR UPDATE"
     * at the DB level. This means if two requests hit this at the exact same
     * millisecond, the second one physically waits for the first transaction
     * to finish before it even reads the data — closing the race condition
     * that a plain "check then insert" approach would miss.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT b FROM Booking b
        WHERE b.slot.id = :slotId
        AND b.status = :status
        AND b.startTime < :endTime
        AND b.endTime > :startTime
        """)
    List<Booking> findOverlappingBookings(
            @Param("slotId") Long slotId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("status") Booking.BookingStatus status
    );
}
