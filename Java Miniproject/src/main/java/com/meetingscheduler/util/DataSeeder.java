package com.meetingscheduler.util;

import java.util.Arrays;
import java.util.List;

import com.meetingscheduler.model.Floor;
import com.meetingscheduler.model.MeetingRoom;
import com.meetingscheduler.repository.FloorRepository;

public class DataSeeder {
    private final FloorRepository floorRepository;

    public DataSeeder(FloorRepository floorRepository) {
        this.floorRepository = floorRepository;
    }

    public void seed() {
        List<MeetingRoom> floorRooms = Arrays.asList(
            new MeetingRoom("001", 12, 10, 10, 40, 20),
            new MeetingRoom("002", 10, 60, 10, 40, 20),
            new MeetingRoom("026", 8, 35, 45, 40, 20)
        );
        floorRepository.save(new Floor("F0", "Ground Floor", floorRooms));
    }
}