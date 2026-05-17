package com.meetingscheduler.util;

import com.meetingscheduler.model.TimeSlot;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility for generating standard office-hours time slots.
 * Slots are 1 hour long, running from 09:00 to 18:00 by default.
 */
public final class TimeSlotUtil {

    // Default office hours
    private static final LocalTime OFFICE_START = LocalTime.of(9,  0);
    private static final LocalTime OFFICE_END   = LocalTime.of(18, 0);
    private static final int       SLOT_MINUTES = 60;

    private TimeSlotUtil() {}

    /**
     * Returns all 1-hour slots between 09:00 and 18:00.
     * e.g. [09:00-10:00, 10:00-11:00, ..., 17:00-18:00]
     */
    public static List<TimeSlot> getStandardSlots() {
        return generateSlots(OFFICE_START, OFFICE_END, SLOT_MINUTES);
    }

    /**
     * Generates slots of {@code slotMinutes} length between start and end.
     */
    public static List<TimeSlot> generateSlots(LocalTime start,
                                                LocalTime end,
                                                int       slotMinutes) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalTime current = start;
        while (current.plusMinutes(slotMinutes).compareTo(end) <= 0) {
            slots.add(new TimeSlot(current, current.plusMinutes(slotMinutes)));
            current = current.plusMinutes(slotMinutes);
        }
        return slots;
    }
}
