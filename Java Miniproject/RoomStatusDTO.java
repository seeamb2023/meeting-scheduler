package com.meetingscheduler.dto;

import com.meetingscheduler.model.RoomStatus;

public class RoomStatusDTO {
    private final String roomNumber;
    private final int capacity;
    private final double mapX;
    private final double mapY;
    private final double mapWidth;
    private final double mapHeight;
    private final RoomStatus status;
    private final String colour;
    private final String bookingId;

    public RoomStatusDTO(String roomNumber, int capacity,
                         double mapX, double mapY,
                         double mapWidth, double mapHeight,
                         RoomStatus status, String colour, String bookingId) {
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.mapX = mapX;
        this.mapY = mapY;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.status = status;
        this.colour = colour;
        this.bookingId = bookingId;
    }

    public String getRoomNumber() { return roomNumber; }
    public int getCapacity() { return capacity; }
    public double getMapX() { return mapX; }
    public double getMapY() { return mapY; }
    public double getMapWidth() { return mapWidth; }
    public double getMapHeight() { return mapHeight; }
    public RoomStatus getStatus() { return status; }
    public String getColour() { return colour; }
    public String getBookingId() { return bookingId; }
}