package com.meetingscheduler.controller;

import java.util.List;

import com.meetingscheduler.model.Floor;
import com.meetingscheduler.service.FloorService;

public class FloorController {
    private final FloorService floorService;

    public FloorController(FloorService floorService) {
        this.floorService = floorService;
    }

    public List<Floor> getAllFloors() {
        return floorService.getAllFloors();
    }

    public Floor getFloor(String id) {
        return floorService.getFloorById(id);
    }
}