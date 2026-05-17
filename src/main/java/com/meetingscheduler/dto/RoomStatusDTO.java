package com.meetingscheduler.dto;

import com.meetingscheduler.model.RoomStatus;

/**
 * Data Transfer Object returned to the frontend for rendering the floor map.
 *
 * The front-end uses:
 *   mapX, mapY, mapWidth, mapHeight  → position the room rectangle on the canvas
 *   roomNumber                        → label shown inside the rectangle
 *   status / colour                   → fill colour of the rectangle
 *       AVAILABLE → white  (#FFFFFF)
 *       BOOKED    → yellow (#FFC107)   booked by the current user
 *       OCCUPIED  → red    (#F44336)   booked by someone else
 *   bookingId  → non-null only when status == BOOKED (so the user can cancel)
 */
public class RoomStatusDTO {

    private final String     roomNumber;
    private final int        capacity;
    private final String     floorId;
    private final double     mapX;
    private final double     mapY;
    private final double     mapWidth;
    private final double     mapHeight;
    private final RoomStatus status;
    private final String     bookingId;   // null unless BOOKED by this user

    public RoomStatusDTO(String     roomNumber,
                         int        capacity,
                         String     floorId,
                         double     mapX,
                         double     mapY,
                         double     mapWidth,
                         double     mapHeight,
                         RoomStatus status,
                         String     bookingId) {
        this.roomNumber = roomNumber;
        this.capacity   = capacity;
        this.floorId    = floorId;
        this.mapX       = mapX;
        this.mapY       = mapY;
        this.mapWidth   = mapWidth;
        this.mapHeight  = mapHeight;
        this.status     = status;
        this.bookingId  = bookingId;
    }

    public String     getRoomNumber() { return roomNumber; }
    public int        getCapacity()   { return capacity; }
    public String     getFloorId()    { return floorId; }
    public double     getMapX()       { return mapX; }
    public double     getMapY()       { return mapY; }
    public double     getMapWidth()   { return mapWidth; }
    public double     getMapHeight()  { return mapHeight; }
    public RoomStatus getStatus()     { return status; }
    public String     getBookingId()  { return bookingId; }

    /** Hex colour string — front-end can use this directly as a fill colour. */
    public String getColour() {
        switch (status) {
            case BOOKED:   return "#FFC107";   // yellow
            case OCCUPIED: return "#F44336";   // red
            default:       return "#FFFFFF";   // white
        }
    }

    @Override
    public String toString() {
        return "RoomStatusDTO{room='" + roomNumber + "', status=" + status +
               ", colour='" + getColour() + "'}";
    }
}
