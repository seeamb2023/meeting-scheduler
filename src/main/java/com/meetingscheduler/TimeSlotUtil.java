package com.meetingscheduler.util;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.meetingscheduler.model.TimeSlot;

public class TimeSlotUtil {
    public static List<TimeSlot> generateTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        for (int hour = 9; hour < 18; hour++) {
            slots.add(new TimeSlot(LocalTime.of(hour, 0), LocalTime.of(hour + 1, 0)));
        }
        return slots;
    }
}