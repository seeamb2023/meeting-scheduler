package com.meetingscheduler.model;

import java.time.LocalTime;
import java.util.Objects;

/**
 * An immutable value object representing a half-hour or hourly time slot.
 * e.g. 09:00 – 10:00
 */
public final class TimeSlot {

    private final LocalTime start;
    private final LocalTime end;

    public TimeSlot(LocalTime start, LocalTime end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("start must be before end");
        }
        this.start = start;
        this.end   = end;
    }

    public LocalTime getStart() { return start; }
    public LocalTime getEnd()   { return end; }

    public String getLabel() {
        return String.format("%02d:%02d – %02d:%02d",
                start.getHour(), start.getMinute(),
                end.getHour(),   end.getMinute());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSlot)) return false;
        TimeSlot ts = (TimeSlot) o;
        return start.equals(ts.start) && end.equals(ts.end);
    }

    @Override
    public int hashCode() { return Objects.hash(start, end); }

    @Override
    public String toString() { return getLabel(); }
}
