package com.meetingscheduler.model;

/**
 * Represents the visual status of a meeting room on the floor map.
 *
 * WHITE  (AVAILABLE) – room is free for the selected slot
 * YELLOW (BOOKED)    – room is booked by the current session user
 * RED    (OCCUPIED)  – room is already taken by someone else
 */
public enum RoomStatus {
    AVAILABLE,   // white
    BOOKED,      // yellow  – booked by the requesting user in this session
    OCCUPIED     // red     – booked by another user
}
