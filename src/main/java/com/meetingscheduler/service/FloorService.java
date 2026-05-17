package com.meetingscheduler.service;

import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.model.Floor;
import com.meetingscheduler.repository.FloorRepository;

import java.util.List;

/**
 * Business logic for floor management.
 */
public class FloorService {

    private final FloorRepository floorRepo;

    public FloorService(FloorRepository floorRepo) {
        this.floorRepo = floorRepo;
    }

    /** Returns all floors, ordered by floor number. */
    public List<Floor> getAllFloors() {
        List<Floor> floors = floorRepo.findAll();
        floors.sort((a, b) -> Integer.compare(a.getFloorNumber(), b.getFloorNumber()));
        return floors;
    }

    /** Returns the floor with the given id, or throws if not found. */
    public Floor getFloorById(String id) {
        return floorRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Floor not found: " + id));
    }

    /** Creates and persists a new floor. */
    public Floor createFloor(Floor floor) {
        return floorRepo.save(floor);
    }
}
