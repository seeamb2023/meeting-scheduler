package com.meetingscheduler.util;

import com.meetingscheduler.model.Floor;
import com.meetingscheduler.model.MeetingRoom;
import com.meetingscheduler.repository.FloorRepository;

/**
 * Seeds the in-memory store with the college building's two floors.
 *
 * ── PLACEHOLDER COORDINATES ──────────────────────────────────────────────────
 * Map coordinates (mapX, mapY, mapWidth, mapHeight) are set to placeholder
 * values and MUST be replaced once the actual floor-map image is provided.
 * All values are percentage-based (0–100) relative to the floor-plan canvas.
 *
 * Room numbers follow college convention: 1xx = Floor 1, 2xx = Floor 2.
 * Call DataSeeder.seed(floorRepo) once at application startup.
 */
public final class DataSeeder {

    private DataSeeder() {}

    public static void seed(FloorRepository floorRepo) {
        seedFloor1(floorRepo);
        seedFloor2(floorRepo);
    }

    // ── Floor 1 ───────────────────────────────────────────────────────────
    // TODO: Replace mapX, mapY, mapWidth, mapHeight with actual values
    //       once the floor-map image is shared.

    private static void seedFloor1(FloorRepository repo) {
        Floor f1 = new Floor("F1", "Floor 1", 1);

        // new MeetingRoom(roomNumber, capacity, mapX, mapY, mapWidth, mapHeight)
        f1.addRoom(new MeetingRoom("101", 30,  5,  5, 25, 18));  // placeholder coords
        f1.addRoom(new MeetingRoom("102", 20, 35,  5, 25, 18));
        f1.addRoom(new MeetingRoom("103", 15, 65,  5, 25, 18));
        f1.addRoom(new MeetingRoom("104", 40,  5, 40, 25, 18));
        f1.addRoom(new MeetingRoom("105", 20, 35, 40, 25, 18));
        f1.addRoom(new MeetingRoom("106", 10, 65, 40, 25, 18));

        repo.save(f1);
    }

    // ── Floor 2 ───────────────────────────────────────────────────────────

    private static void seedFloor2(FloorRepository repo) {
        Floor f2 = new Floor("F2", "Floor 2", 2);

        f2.addRoom(new MeetingRoom("201", 30,  5,  5, 25, 18));
        f2.addRoom(new MeetingRoom("202", 20, 35,  5, 25, 18));
        f2.addRoom(new MeetingRoom("203", 15, 65,  5, 25, 18));
        f2.addRoom(new MeetingRoom("204", 40,  5, 40, 25, 18));
        f2.addRoom(new MeetingRoom("205", 20, 35, 40, 25, 18));
        f2.addRoom(new MeetingRoom("206", 10, 65, 40, 25, 18));

        repo.save(f2);
    }
}
