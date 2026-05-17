package com.meetingscheduler.repository;

import com.meetingscheduler.model.Floor;

import java.util.List;
import java.util.Optional;

/**
 * Data-access contract for Floor entities.
 * Swap the in-memory implementation with a JPA one without changing service code.
 */
public interface FloorRepository {

    List<Floor>     findAll();
    Optional<Floor> findById(String id);
    Floor           save(Floor floor);
    void            deleteById(String id);
}
