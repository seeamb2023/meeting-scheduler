package com.meetingscheduler.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Input DTO for creating a new booking.
 *
 * Users are identified by their employee number (staff) or roll number (students).
 * Bookings are always exactly 1 hour; endTime is derived automatically as
 * startTime + 1 hour — callers never supply it.
 *
 * Form flow: floor → date → start slot → room number → confirm
 */
public class BookingRequestDTO {

    /** Employee number (e.g. "EMP042") or student roll number (e.g. "2024CS045"). */
    private String    rollOrEmpNumber;
    private String    floorId;
    private String    roomNumber;      // e.g. "101", "202"
    private LocalDate date;
    private LocalTime startTime;       // endTime = startTime + 1 hour (always)
    private String    title;           // optional meeting/purpose label

    // Default constructor for JSON deserialisation
    public BookingRequestDTO() {}

    public BookingRequestDTO(String    rollOrEmpNumber,
                             String    floorId,
                             String    roomNumber,
                             LocalDate date,
                             LocalTime startTime,
                             String    title) {
        this.rollOrEmpNumber = rollOrEmpNumber;
        this.floorId         = floorId;
        this.roomNumber      = roomNumber;
        this.date            = date;
        this.startTime       = startTime;
        this.title           = title;
    }

    // ── Accessors ──────────────────────────────────────────────────────────

    public String    getRollOrEmpNumber() { return rollOrEmpNumber; }
    public String    getFloorId()         { return floorId; }
    public String    getRoomNumber()      { return roomNumber; }
    public LocalDate getDate()            { return date; }
    public LocalTime getStartTime()       { return startTime; }

    /** Derived — always startTime + 1 hour. */
    public LocalTime getEndTime()         { return startTime.plusHours(1); }

    public String    getTitle()           { return title; }

    // ── Mutators (for JSON deserialisation) ────────────────────────────────

    public void setRollOrEmpNumber(String id)  { this.rollOrEmpNumber = id; }
    public void setFloorId(String floorId)     { this.floorId         = floorId; }
    public void setRoomNumber(String room)     { this.roomNumber      = room; }
    public void setDate(LocalDate date)        { this.date            = date; }
    public void setStartTime(LocalTime start)  { this.startTime       = start; }
    public void setTitle(String title)         { this.title           = title; }
}
