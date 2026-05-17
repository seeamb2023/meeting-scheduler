package com.meetingscheduler.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class BookingRequestDTO {
    private final String rollOrEmpNumber;
    private final String floorId;
    private final String roomNumber;
    private final LocalDate date;
    private final LocalTime startTime;
    private final String title;

    public BookingRequestDTO(String rollOrEmpNumber, String floorId,
                             String roomNumber, LocalDate date,
                             LocalTime startTime, String title) {
        this.rollOrEmpNumber = rollOrEmpNumber;
        this.floorId = floorId;
        this.roomNumber = roomNumber;
        this.date = date;
        this.startTime = startTime;
        this.title = title;
    }

    public String getRollOrEmpNumber() { return rollOrEmpNumber; }
    public String getFloorId() { return floorId; }
    public String getRoomNumber() { return roomNumber; }
    public java.time.LocalDate getDate() { return date; }
    public java.time.LocalTime getStartTime() { return startTime; }
    public String getTitle() { return title; }
}