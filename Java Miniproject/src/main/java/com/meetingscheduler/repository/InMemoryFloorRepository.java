package com.meetingscheduler.repository;

import com.meetingscheduler.model.Floor;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryFloorRepository implements FloorRepository {
    private final ConcurrentHashMap<String, Floor> floors = new ConcurrentHashMap<>();

    public void save(Floor floor) {
        floors.put(floor.getId(), floor);
    }

    @Override
    public Optional<Floor> findById(String id) {
        return Optional.ofNullable(floors.get(id));
    }

    @Override
    public List<Floor> findAll() {
        return floors.values().stream().collect(Collectors.toList());
    }
}