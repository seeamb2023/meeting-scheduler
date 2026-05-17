package com.meetingscheduler.controller;

import com.meetingscheduler.dto.RoomStatusDTO;
import com.meetingscheduler.model.TimeSlot;
import com.meetingscheduler.service.RoomService;
import com.meetingscheduler.util.TimeSlotUtil;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * REST Controller for Room availability and floor-map status.
 *
 * GET /api/floors/{floorId}/map?date=&start=&user=
 *     → RoomStatusDTO[] (colour-coded status for every room on the floor)
 *
 * GET /api/timeslots
 *     → TimeSlot[] (standard 09:00–18:00 hourly slots)
 */
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * GET /api/floors/{floorId}/map
     *
     * @param floorId         floor to render
     * @param date            e.g. "2025-08-15"
     * @param startTime       slot start "HH:mm" — end is always startTime + 1h
     * @param rollOrEmpNumber viewing user (to colour their own bookings yellow)
     */
    public List<RoomStatusDTO> getFloorMapStatus(String    floorId,
                                                  LocalDate date,
                                                  LocalTime startTime,
                                                  String    rollOrEmpNumber) {
        return roomService.getFloorMapStatus(floorId, date, startTime, rollOrEmpNumber);
    }

    /**
     * GET /api/timeslots
     * Returns the standard 09:00–18:00 hourly slots for the time picker.
     */
    public List<TimeSlot> getTimeSlots() {
        return TimeSlotUtil.getStandardSlots();
    }
}
