package com.meetingscheduler.model;

import java.util.List;

public class Floor {
    private final String id;
    private final String name;
    private final List<MeetingRoom> rooms;

    public Floor(String id, String name, List<MeetingRoom> rooms) {
        this.id = id;
        this.name = name;
        this.rooms = rooms;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<MeetingRoom> getRooms() { return rooms; }
}