package com.meetingscheduler.controller;

import com.meetingscheduler.model.Floor;
import com.meetingscheduler.service.FloorService;

import java.util.List;

/**
 * REST Controller for Floor resources.
 *
 * When wired with a framework (Spring Boot / Javalin / Jersey) annotate with:
 *   @RestController  @RequestMapping("/api/floors")
 *
 * Endpoints:
 *   GET  /api/floors          → list all floors
 *   GET  /api/floors/{id}     → get one floor (includes its rooms)
 *
 * This class is framework-agnostic: it holds only business delegation.
 * The framework adapter (Spring, Javalin, etc.) calls these methods directly.
 */
public class FloorController {

    private final FloorService floorService;

    public FloorController(FloorService floorService) {
        this.floorService = floorService;
    }

    /**
     * GET /api/floors
     * Returns all floors sorted by floor number.
     */
    public List<Floor> getAllFloors() {
        return floorService.getAllFloors();
    }

    /**
     * GET /api/floors/{id}
     * Returns a single floor with its list of rooms (including map coordinates).
     */
    public Floor getFloor(String id) {
        return floorService.getFloorById(id);
    }
}
