package com.meetingscheduler.controller;

import java.util.List;

import com.meetingscheduler.dto.BookingRequestDTO;
import com.meetingscheduler.model.Booking;
import com.meetingscheduler.service.BookingService;

public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public Booking createBooking(BookingRequestDTO dto) {
        return bookingService.createBooking(dto);
    }

    public Booking cancelBooking(String bookingId, String userId) {
        bookingService.cancelBooking(bookingId, userId);
        return bookingService.getBooking(bookingId);
    }

    public Booking getBooking(String bookingId) {
        return bookingService.getBooking(bookingId);
    }

    public List<Booking> getUserBookings(String rollOrEmpNumber) {
        return bookingService.getUserBookings(rollOrEmpNumber);
    }

    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }
}