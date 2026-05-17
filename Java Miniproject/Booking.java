package com.meetingscheduler.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class Booking {
    private final String id;
    private final String rollOrEmpNumber;
    private final String floorId;
    private final String roomNumber;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String title;
    private BookingStatus status;

    public Booking(String rollOrEmpNumber, String floorId, String roomNumber,
                   LocalDate date, LocalTime startTime, LocalTime endTime, String title) {
        this.id = UUID.randomUUID().toString();
        this.rollOrEmpNumber = rollOrEmpNumber;
        this.floorId = floorId;
        this.roomNumber = roomNumber;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.title = title;
        this.status = BookingStatus.CONFIRMED;
    }

    public String getId() { return id; }
    public String getRollOrEmpNumber() { return rollOrEmpNumber; }
    public String getFloorId() { return floorId; }
    public String getRoomNumber() { return roomNumber; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getTitle() { return title; }
    public BookingStatus getStatus() { return status; }

    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }
}