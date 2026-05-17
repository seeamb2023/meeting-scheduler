package com.meetingscheduler.repository;

import com.meetingscheduler.model.Booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> store = new ConcurrentHashMap<>();

    @Override public List<Booking> findAll() { return new ArrayList<>(store.values()); }

    @Override public Optional<Booking> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override public List<Booking> findByRoomAndDate(String roomNumber, LocalDate date) {
        return store.values().stream()
                .filter(b -> b.getRoomNumber().equals(roomNumber) && b.getDate().equals(date))
                .collect(Collectors.toList());
    }

    @Override public List<Booking> findByRollOrEmpNumber(String rollOrEmpNumber) {
        return store.values().stream()
                .filter(b -> b.getRollOrEmpNumber().equals(rollOrEmpNumber))
                .collect(Collectors.toList());
    }

    @Override public List<Booking> findConflicts(String roomNumber, LocalDate date,
                                                   LocalTime start, LocalTime end) {
        return store.values().stream()
                .filter(b -> b.getRoomNumber().equals(roomNumber))
                .filter(b -> b.overlapsWith(date, start, end))
                .collect(Collectors.toList());
    }

    @Override public Booking save(Booking booking) {
        store.put(booking.getId(), booking);
        return booking;
    }

    @Override public void deleteById(String id) { store.remove(id); }
}
