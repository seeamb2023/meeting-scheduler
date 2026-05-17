package com.meetingscheduler.model;

import java.util.Objects;

/**
 * A bookable room on a specific floor of the college building.
 *
 * Rooms are identified purely by their room number (e.g. "101", "202").
 * The id field returns the same value as roomNumber.
 *
 * Map coordinates (mapX, mapY, mapWidth, mapHeight) are percentage-based (0–100)
 * so the front-end can scale them to any canvas size.
 * These will be updated from the actual building map once provided.
 */
public class MeetingRoom {

    private final String roomNumber;   // e.g. "101", "202" — unique id per floor
    private final int    capacity;     // max number of occupants
    private String       floorId;      // set by Floor.addRoom()

    // Floor-map rendering coordinates (percentage-based, 0–100)
    private final double mapX;
    private final double mapY;
    private final double mapWidth;
    private final double mapHeight;

    public MeetingRoom(String roomNumber,
                       int    capacity,
                       double mapX,
                       double mapY,
                       double mapWidth,
                       double mapHeight) {
        this.roomNumber = Objects.requireNonNull(roomNumber);
        this.capacity   = capacity;
        this.mapX       = mapX;
        this.mapY       = mapY;
        this.mapWidth   = mapWidth;
        this.mapHeight  = mapHeight;
    }

    // ── Accessors ──────────────────────────────────────────────────────────

    /** Same as roomNumber — used as the unique key in repositories. */
    public String getId()         { return roomNumber; }
    public String getRoomNumber() { return roomNumber; }
    public int    getCapacity()   { return capacity; }
    public String getFloorId()    { return floorId; }
    public double getMapX()       { return mapX; }
    public double getMapY()       { return mapY; }
    public double getMapWidth()   { return mapWidth; }
    public double getMapHeight()  { return mapHeight; }

    void setFloorId(String floorId) { this.floorId = floorId; }

    @Override
    public String toString() {
        return "MeetingRoom{number='" + roomNumber +
               "', floor='" + floorId + "', capacity=" + capacity + '}';
    }
}
