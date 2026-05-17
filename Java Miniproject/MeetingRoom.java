package com.meetingscheduler.model;

public class MeetingRoom {
    private final String roomNumber;
    private final int capacity;
    private final double mapX;
    private final double mapY;
    private final double mapWidth;
    private final double mapHeight;

    public MeetingRoom(String roomNumber, int capacity,
                       double mapX, double mapY,
                       double mapWidth, double mapHeight) {
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.mapX = mapX;
        this.mapY = mapY;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }

    public String getRoomNumber() { return roomNumber; }
    public int getCapacity() { return capacity; }
    public double getMapX() { return mapX; }
    public double getMapY() { return mapY; }
    public double getMapWidth() { return mapWidth; }
    public double getMapHeight() { return mapHeight; }
}