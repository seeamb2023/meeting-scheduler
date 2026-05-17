package com.meetingscheduler.controller;

import com.meetingscheduler.dto.RoomStatusDTO;
import com.meetingscheduler.model.TimeSlot;
import com.meetingscheduler.service.RoomService;
import com.meetingscheduler.util.TimeSlotUtil;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    public List<RoomStatusDTO> getFloorMapStatus(String floorId, LocalDate date, LocalTime start, String user) {
        return roomService.getFloorMapStatus(floorId, date, start, user);
    }

    public List<TimeSlot> getTimeSlots() {
        return TimeSlotUtil.generateTimeSlots();
    }
}