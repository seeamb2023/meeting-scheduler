package com.meetingscheduler.repository;

import java.util.List;
import java.util.Optional;

import com.meetingscheduler.model.Floor;

public interface FloorRepository {
    void save(Floor floor);  // Add this line
    Optional<Floor> findById(String id);
    List<Floor> findAll();
}