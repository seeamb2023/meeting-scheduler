package com.meetingscheduler.service;

import java.util.List;

import com.meetingscheduler.model.Floor;
import com.meetingscheduler.repository.FloorRepository;

public class FloorService {
    private final FloorRepository floorRepository;

    public FloorService(FloorRepository floorRepository) {
        this.floorRepository = floorRepository;
    }

    public List<Floor> getAllFloors() {
        return floorRepository.findAll();
    }

    public Floor getFloorById(String id) {
        return floorRepository.findById(id).orElse(null);
    }
}