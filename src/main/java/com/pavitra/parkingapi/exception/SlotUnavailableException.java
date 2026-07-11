package com.pavitra.parkingapi.exception;

/**
 * Thrown when a requested slot/time-window is already booked.
 * This is the exception the overlap-check throws — it's what turns a raw
 * "list of overlapping bookings" into a clear, client-facing error.
 */
public class SlotUnavailableException extends RuntimeException {
    public SlotUnavailableException(String message) {
        super(message);
    }
}
