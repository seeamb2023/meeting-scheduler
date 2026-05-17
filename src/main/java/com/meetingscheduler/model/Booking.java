package com.meetingscheduler.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

/**
 * A confirmed 1-hour booking of a room for a specific start slot.
 *
 * Users are identified by their employee number (staff) or roll number (students).
 * End time is always startTime + 1 hour — never stored separately.
 */
public class Booking {

    private final String    id;
    private final String    roomNumber;
    private final String    floorId;
    private final String    rollOrEmpNumber;   // e.g. "EMP042" or "2024CS045"
    private final LocalDate date;
    private final LocalTime startTime;
    private final String    title;             // optional meeting purpose

    private BookingStatus status;

    public Booking(String    roomNumber,
                   String    floorId,
                   String    rollOrEmpNumber,
                   LocalDate date,
                   LocalTime startTime,
                   String    title) {
        this.id              = UUID.randomUUID().toString();
        this.roomNumber      = Objects.requireNonNull(roomNumber);
        this.floorId         = Objects.requireNonNull(floorId);
        this.rollOrEmpNumber = Objects.requireNonNull(rollOrEmpNumber);
        this.date            = Objects.requireNonNull(date);
        this.startTime       = Objects.requireNonNull(startTime);
        this.title           = title != null ? title : "Meeting";
        this.status          = BookingStatus.CONFIRMED;
    }

    // ── Accessors ──────────────────────────────────────────────────────────

    public String        getId()              { return id; }
    public String        getRoomNumber()      { return roomNumber; }
    public String        getFloorId()         { return floorId; }
    public String        getRollOrEmpNumber() { return rollOrEmpNumber; }
    public LocalDate     getDate()            { return date; }
    public LocalTime     getStartTime()       { return startTime; }
    /** Always startTime + 1 hour. */
    public LocalTime     getEndTime()         { return startTime.plusHours(1); }
    public String        getTitle()           { return title; }
    public BookingStatus getStatus()          { return status; }

    public void setStatus(BookingStatus status) { this.status = status; }

    /**
     * Returns true if this booking's 1-hour window overlaps with [start, end).
     * Ignores cancelled bookings.
     */
    public boolean overlapsWith(LocalDate date, LocalTime start, LocalTime end) {
        if (!this.date.equals(date)) return false;
        if (this.status == BookingStatus.CANCELLED) return false;
        LocalTime thisEnd = this.startTime.plusHours(1);
        return this.startTime.isBefore(end) && thisEnd.isAfter(start);
    }

    @Override
    public String toString() {
        return "Booking{id='" + id + "', room='" + roomNumber +
               "', user='" + rollOrEmpNumber + "', date=" + date +
               ", " + startTime + "-" + getEndTime() + ", status=" + status + '}';
    }

    // ── Nested enum ────────────────────────────────────────────────────────

    public enum BookingStatus {
        CONFIRMED,
        CANCELLED
    }
}
