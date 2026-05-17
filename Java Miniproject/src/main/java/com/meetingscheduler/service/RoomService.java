package com.meetingscheduler.service;

import com.meetingscheduler.dto.RoomStatusDTO;
import com.meetingscheduler.model.Booking;
import com.meetingscheduler.model.Floor;
import com.meetingscheduler.model.RoomStatus;
import com.meetingscheduler.repository.BookingRepository;
import com.meetingscheduler.repository.FloorRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class RoomService {
    private final FloorRepository floorRepository;
    private final BookingRepository bookingRepository;

    public RoomService(FloorRepository floorRepository, BookingRepository bookingRepository) {
        this.floorRepository = floorRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<RoomStatusDTO> getFloorMapStatus(String floorId, LocalDate date,
            LocalTime startTime, String currentUser) {
        Floor floor = floorRepository.findById(floorId)
            .orElseThrow(() -> new RuntimeException("Floor not found: " + floorId));
        LocalTime endTime = startTime.plusHours(1);

        return floor.getRooms().stream().map(room -> {
            Booking conflictingBooking = bookingRepository.findAll().stream()
                .filter(b -> b.getFloorId().equals(floorId))
                .filter(b -> b.getRoomNumber().equals(room.getRoomNumber()))
                .filter(b -> b.getDate().equals(date))
                .filter(b -> !b.getStatus().name().equals("CANCELLED"))
                .filter(b -> hasTimeOverlap(b.getStartTime(), b.getEndTime(), startTime, endTime))
                .findFirst().orElse(null);

            RoomStatus status;
            String colour;

            if (conflictingBooking == null) {
                status = RoomStatus.AVAILABLE;
                colour = "#4CAF50"; // green
            } else if (conflictingBooking.getRollOrEmpNumber().equals(currentUser)) {
                status = RoomStatus.BOOKED;
                colour = "#FFC107"; // yellow
            } else {
                status = RoomStatus.OCCUPIED;
                colour = "#F44336"; // red
            }

            return new RoomStatusDTO(room.getRoomNumber(), room.getCapacity(),
                    room.getMapX(), room.getMapY(),
                    room.getMapWidth(), room.getMapHeight(),
                    status, colour,
                    conflictingBooking != null ? conflictingBooking.getId() : null);
        }).collect(Collectors.toList());
    }

    private boolean hasTimeOverlap(LocalTime existingStart, LocalTime existingEnd,
                                   LocalTime requestStart, LocalTime requestEnd) {
        return existingStart.isBefore(requestEnd) && requestStart.isBefore(existingEnd);
    }
}