package com.meetingscheduler.exception;

/** Thrown when a booking request conflicts with an existing reservation. */
public class BookingConflictException extends RuntimeException {
    public BookingConflictException(String message) {
        super(message);
    }
}
