package com.meetingscheduler.service;

import com.meetingscheduler.dto.RoomStatusDTO;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.model.*;
import com.meetingscheduler.repository.BookingRepository;
import com.meetingscheduler.repository.FloorRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core service that drives the floor-map colour coding.
 *
 *   WHITE  → AVAILABLE  : no booking for this slot
 *   YELLOW → BOOKED     : booked by the requesting user (their roll/emp number)
 *   RED    → OCCUPIED   : booked by someone else
 *
 * Since bookings are fixed 1-hour slots, callers pass only startTime;
 * endTime is always startTime + 1 hour.
 */
public class RoomService {

    private final FloorRepository   floorRepo;
    private final BookingRepository bookingRepo;

    public RoomService(FloorRepository floorRepo, BookingRepository bookingRepo) {
        this.floorRepo   = floorRepo;
        this.bookingRepo = bookingRepo;
    }

    // ──────────────────────────────────────────────────────────────────────
    // Floor-map: full colour-coded snapshot for all rooms on a floor
    // ──────────────────────────────────────────────────────────────────────

    /**
     * Returns one RoomStatusDTO per room on the given floor for a 1-hour slot
     * starting at startTime.
     *
     * @param floorId         target floor (e.g. "F1")
     * @param date            calendar date
     * @param startTime       slot start — endTime is startTime + 1 hour
     * @param rollOrEmpNumber the user viewing the map (to highlight their bookings)
     */
    public List<RoomStatusDTO> getFloorMapStatus(String    floorId,
                                                  LocalDate date,
                                                  LocalTime startTime,
                                                  String    rollOrEmpNumber) {
        Floor floor = floorRepo.findById(floorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Floor not found: " + floorId));

        LocalTime endTime = startTime.plusHours(1);

        return floor.getRooms().stream()
                .map(room -> buildDTO(room, date, startTime, endTime, rollOrEmpNumber))
                .collect(Collectors.toList());
    }

    // ──────────────────────────────────────────────────────────────────────
    // Single-room status check
    // ──────────────────────────────────────────────────────────────────────

    public RoomStatus getRoomStatus(String    roomNumber,
                                    LocalDate date,
                                    LocalTime startTime,
                                    String    rollOrEmpNumber) {
        LocalTime endTime = startTime.plusHours(1);
        List<Booking> conflicts =
                bookingRepo.findConflicts(roomNumber, date, startTime, endTime);

        if (conflicts.isEmpty()) return RoomStatus.AVAILABLE;

        boolean isOwn = conflicts.stream()
                .anyMatch(b -> b.getRollOrEmpNumber().equals(rollOrEmpNumber));
        return isOwn ? RoomStatus.BOOKED : RoomStatus.OCCUPIED;
    }

    // ──────────────────────────────────────────────────────────────────────
    // Helper
    // ──────────────────────────────────────────────────────────────────────

    private RoomStatusDTO buildDTO(MeetingRoom room,
                                   LocalDate   date,
                                   LocalTime   startTime,
                                   LocalTime   endTime,
                                   String      rollOrEmpNumber) {
        List<Booking> conflicts =
                bookingRepo.findConflicts(room.getId(), date, startTime, endTime);

        RoomStatus status;
        String     bookingId = null;

        if (conflicts.isEmpty()) {
            status = RoomStatus.AVAILABLE;
        } else {
            Booking ownBooking = conflicts.stream()
                    .filter(b -> b.getRollOrEmpNumber().equals(rollOrEmpNumber))
                    .findFirst()
                    .orElse(null);
            if (ownBooking != null) {
                status    = RoomStatus.BOOKED;
                bookingId = ownBooking.getId();
            } else {
                status = RoomStatus.OCCUPIED;
            }
        }

        return new RoomStatusDTO(
                room.getRoomNumber(),
                room.getCapacity(),
                room.getFloorId(),
                room.getMapX(),
                room.getMapY(),
                room.getMapWidth(),
                room.getMapHeight(),
                status,
                bookingId
        );
    }
}
