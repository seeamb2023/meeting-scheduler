package com.meetingscheduler.repository;

import com.meetingscheduler.model.Floor;
import java.util.List;
import java.util.Optional;

public interface FloorRepository {
    Optional<Floor> findById(String id);
    List<Floor> findAll();
}