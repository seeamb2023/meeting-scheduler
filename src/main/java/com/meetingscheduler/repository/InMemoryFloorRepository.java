package com.meetingscheduler.repository;

import com.meetingscheduler.model.Floor;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory store for Floor objects.
 * Pre-seeded with sample data via DataSeeder at startup.
 */
public class InMemoryFloorRepository implements FloorRepository {

    private final Map<String, Floor> store = new ConcurrentHashMap<>();

    @Override
    public List<Floor> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<Floor> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Floor save(Floor floor) {
        store.put(floor.getId(), floor);
        return floor;
    }

    @Override
    public void deleteById(String id) {
        store.remove(id);
    }
}
