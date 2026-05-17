package com.meetingscheduler.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a physical floor in the building.
 * A floor contains one or more meeting rooms whose positions are stored
 * as (x, y) coordinates used to render the floor map.
 */
public class Floor {

    private final String id;          // e.g. "F1", "F2"
    private final String name;        // e.g. "Floor 1 – East Wing"
    private final int floorNumber;

    private final List<MeetingRoom> rooms;

    public Floor(String id, String name, int floorNumber) {
        this.id          = Objects.requireNonNull(id);
        this.name        = Objects.requireNonNull(name);
        this.floorNumber = floorNumber;
        this.rooms       = new ArrayList<>();
    }

    // ── Accessors ──────────────────────────────────────────────────────────

    public String getId()          { return id; }
    public String getName()        { return name; }
    public int    getFloorNumber() { return floorNumber; }

    /** Returns an unmodifiable view of the rooms list. */
    public List<MeetingRoom> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    // ── Mutators ───────────────────────────────────────────────────────────

    /** Adds a room to this floor. Also sets the room's floorId back-reference. */
    public void addRoom(MeetingRoom room) {
        room.setFloorId(this.id);
        rooms.add(room);
    }

    @Override
    public String toString() {
        return "Floor{id='" + id + "', name='" + name + "', rooms=" + rooms.size() + '}';
    }
}
