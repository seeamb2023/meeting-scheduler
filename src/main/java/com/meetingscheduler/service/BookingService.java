package com.meetingscheduler.service;

import com.meetingscheduler.dto.BookingRequestDTO;
import com.meetingscheduler.exception.BookingConflictException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.model.Booking;
import com.meetingscheduler.model.MeetingRoom;
import com.meetingscheduler.repository.BookingRepository;
import com.meetingscheduler.repository.FloorRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for creating, cancelling, and querying bookings.
 *
 * All slots are exactly 1 hour. Conflict detection uses Booking.overlapsWith(),
 * which checks: thisStart < end  AND  (thisStart+1h) > start.
 */
public class BookingService {

    private final BookingRepository bookingRepo;
    private final FloorRepository   floorRepo;

    public BookingService(BookingRepository bookingRepo, FloorRepository floorRepo) {
        this.bookingRepo = bookingRepo;
        this.floorRepo   = floorRepo;
    }

    // ── Create ─────────────────────────────────────────────────────────────

    /**
     * Books a room for a 1-hour slot.
     *
     * @throws ResourceNotFoundException if floor or room doesn't exist
     * @throws BookingConflictException  if the slot is already taken
     */
    public Booking createBooking(BookingRequestDTO req) {
        // 1. Validate floor
        var floor = floorRepo.findById(req.getFloorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Floor not found: " + req.getFloorId()));

        // 2. Validate room belongs to that floor
        MeetingRoom room = floor.getRooms().stream()
                .filter(r -> r.getRoomNumber().equals(req.getRoomNumber()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room " + req.getRoomNumber() +
                        " not found on floor " + req.getFloorId()));

        // 3. Conflict check (endTime derived inside DTO as startTime + 1h)
        List<Booking> conflicts = bookingRepo.findConflicts(
                room.getRoomNumber(), req.getDate(),
                req.getStartTime(), req.getEndTime());

        if (!conflicts.isEmpty()) {
            throw new BookingConflictException(
                    "Room " + room.getRoomNumber() +
                    " is already booked at " + req.getStartTime() +
                    " on " + req.getDate());
        }

        // 4. Persist
        Booking booking = new Booking(
                room.getRoomNumber(),
                floor.getId(),
                req.getRollOrEmpNumber(),
                req.getDate(),
                req.getStartTime(),
                req.getTitle()
        );
        return bookingRepo.save(booking);
    }

    // ── Cancel ─────────────────────────────────────────────────────────────

    /**
     * Cancels a booking. Only the person who made it can cancel.
     *
     * @throws ResourceNotFoundException if booking doesn't exist
     * @throws SecurityException         if rollOrEmpNumber doesn't match
     */
    public Booking cancelBooking(String bookingId, String rollOrEmpNumber) {
        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + bookingId));

        if (!booking.getRollOrEmpNumber().equals(rollOrEmpNumber)) {
            throw new SecurityException(
                    rollOrEmpNumber + " cannot cancel booking " + bookingId);
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        return bookingRepo.save(booking);
    }

    // ── Queries ────────────────────────────────────────────────────────────

    public List<Booking> getBookingsForRoomOnDate(String roomNumber, LocalDate date) {
        return bookingRepo.findByRoomAndDate(roomNumber, date);
    }

    public List<Booking> getBookingsForUser(String rollOrEmpNumber) {
        return bookingRepo.findByRollOrEmpNumber(rollOrEmpNumber);
    }

    public List<Booking> getAllBookings() { return bookingRepo.findAll(); }

    public Booking getBookingById(String id) {
        return bookingRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + id));
    }
}
