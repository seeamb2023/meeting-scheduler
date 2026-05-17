package com.meetingscheduler.controller;

import com.meetingscheduler.dto.BookingRequestDTO;
import com.meetingscheduler.model.Booking;
import com.meetingscheduler.service.BookingService;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Booking resources.
 *
 * POST   /api/bookings                              → create booking
 * DELETE /api/bookings/{id}?user={rollOrEmpNumber}  → cancel booking
 * GET    /api/bookings/{id}                         → get single booking
 * GET    /api/bookings?user={rollOrEmpNumber}        → all bookings for a user
 * GET    /api/bookings?room={number}&date={date}     → bookings for room on date
 * GET    /api/bookings                               → all bookings (admin)
 */
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** POST /api/bookings */
    public Booking createBooking(BookingRequestDTO request) {
        return bookingService.createBooking(request);
    }

    /** DELETE /api/bookings/{id}?user={rollOrEmpNumber} */
    public Booking cancelBooking(String bookingId, String rollOrEmpNumber) {
        return bookingService.cancelBooking(bookingId, rollOrEmpNumber);
    }

    /** GET /api/bookings/{id} */
    public Booking getBooking(String id) {
        return bookingService.getBookingById(id);
    }

    /** GET /api/bookings?user={rollOrEmpNumber} */
    public List<Booking> getBookingsForUser(String rollOrEmpNumber) {
        return bookingService.getBookingsForUser(rollOrEmpNumber);
    }

    /** GET /api/bookings?room={roomNumber}&date={date} */
    public List<Booking> getBookingsForRoomOnDate(String roomNumber, LocalDate date) {
        return bookingService.getBookingsForRoomOnDate(roomNumber, date);
    }

    /** GET /api/bookings */
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }
}
