package com.meetingscheduler.service;

import com.meetingscheduler.dto.BookingRequestDTO;
import com.meetingscheduler.exception.BookingConflictException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.model.Booking;
import com.meetingscheduler.model.BookingStatus;
import com.meetingscheduler.repository.BookingRepository;
import com.meetingscheduler.repository.FloorRepository;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class BookingService {
    private final BookingRepository bookingRepository;
    private final FloorRepository floorRepository;

    public BookingService(BookingRepository bookingRepository, FloorRepository floorRepository) {
        this.bookingRepository = bookingRepository;
        this.floorRepository = floorRepository;
    }

    public Booking createBooking(BookingRequestDTO dto) {
        floorRepository.findById(dto.getFloorId())
            .orElseThrow(() -> new ResourceNotFoundException("Floor not found: " + dto.getFloorId()));

        LocalTime endTime = dto.getStartTime().plusHours(1);

        List<Booking> conflicts = bookingRepository.findAll().stream()
            .filter(b -> b.getFloorId().equals(dto.getFloorId()))
            .filter(b -> b.getRoomNumber().equals(dto.getRoomNumber()))
            .filter(b -> b.getDate().equals(dto.getDate()))
            .filter(b -> !b.getStatus().name().equals("CANCELLED"))
            .filter(b -> hasTimeOverlap(b.getStartTime(), b.getEndTime(), dto.getStartTime(), endTime))
            .collect(Collectors.toList());

        if (!conflicts.isEmpty()) {
            Booking conflict = conflicts.get(0);
            throw new BookingConflictException(
                String.format("Booking conflict: Room %s on %s is already booked from %s to %s on %s. Requested time %s-%s overlaps.",
                    dto.getRoomNumber(), dto.getFloorId(),
                    conflict.getStartTime(), conflict.getEndTime(), dto.getDate(),
                    dto.getStartTime(), endTime));
        }

        Booking booking = new Booking(dto.getRollOrEmpNumber(),
                dto.getFloorId(), dto.getRoomNumber(),
                dto.getDate(), dto.getStartTime(), endTime,
                dto.getTitle());
        return bookingRepository.save(booking);
    }

    public void cancelBooking(String bookingId, String userId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
        boolean isAdmin = "ADMIN".equalsIgnoreCase(userId);
        if (!isAdmin && !booking.getRollOrEmpNumber().equals(userId)) {
            throw new RuntimeException("Only booking owner or admin can cancel");
        }
        booking.cancel();
        bookingRepository.save(booking);
    }

    public Booking getBooking(String bookingId) {
        return bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
    }

    public List<Booking> getUserBookings(String rollOrEmpNumber) {
        return bookingRepository.findAll().stream()
            .filter(b -> b.getRollOrEmpNumber().equals(rollOrEmpNumber))
            .filter(b -> !b.getStatus().name().equals("CANCELLED"))
            .collect(Collectors.toList());
    }

    private boolean hasTimeOverlap(LocalTime existingStart, LocalTime existingEnd,
                                   LocalTime requestStart, LocalTime requestEnd) {
        return existingStart.isBefore(requestEnd) && requestStart.isBefore(existingEnd);
    }
}