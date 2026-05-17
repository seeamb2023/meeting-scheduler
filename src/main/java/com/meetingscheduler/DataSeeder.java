package com.meetingscheduler.util;

import com.meetingscheduler.model.Floor;
import com.meetingscheduler.model.MeetingRoom;
import com.meetingscheduler.repository.FloorRepository;
import java.util.Arrays;
import java.util.List;

public class DataSeeder {
    private final FloorRepository floorRepository;

    public DataSeeder(FloorRepository floorRepository) {
        this.floorRepository = floorRepository;
    }

    public void seed() {
        List<MeetingRoom> f1Rooms = Arrays.asList(
            new MeetingRoom("101", 20, 5, 5, 40, 20),
            new MeetingRoom("102", 15, 50, 5, 40, 20),
            new MeetingRoom("103", 10, 5, 30, 40, 20),
            new MeetingRoom("104", 8, 50, 30, 40, 20),
            new MeetingRoom("105", 6, 5, 55, 40, 20),
            new MeetingRoom("106", 4, 50, 55, 40, 20)
        );
        floorRepository.save(new Floor("F1", "Ground Floor", f1Rooms));

        List<MeetingRoom> f2Rooms = Arrays.asList(
            new MeetingRoom("201", 20, 5, 5, 40, 20),
            new MeetingRoom("202", 15, 50, 5, 40, 20),
            new MeetingRoom("203", 10, 5, 30, 40, 20),
            new MeetingRoom("204", 8, 50, 30, 40, 20),
            new MeetingRoom("205", 6, 5, 55, 40, 20),
            new MeetingRoom("206", 4, 50, 55, 40, 20)
        );
        floorRepository.save(new Floor("F2", "First Floor", f2Rooms));
    }
}