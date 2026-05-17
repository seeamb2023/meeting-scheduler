package com.meetingscheduler.repository;

import com.meetingscheduler.model.Booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    List<Booking>     findAll();
    Optional<Booking> findById(String id);
    List<Booking>     findByRoomAndDate(String roomNumber, LocalDate date);
    List<Booking>     findByRollOrEmpNumber(String rollOrEmpNumber);
    List<Booking>     findConflicts(String roomNumber, LocalDate date,
                                    LocalTime start, LocalTime end);
    Booking           save(Booking booking);
    void              deleteById(String id);
}
