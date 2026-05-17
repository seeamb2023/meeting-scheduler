package com.meetingscheduler;

import com.meetingscheduler.dto.BookingRequestDTO;
import com.meetingscheduler.exception.BookingConflictException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.model.Booking;
import com.meetingscheduler.model.RoomStatus;
import com.meetingscheduler.dto.RoomStatusDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class BookingServiceTest {

    private static final LocalDate TODAY   = LocalDate.now();
    private static final String    FACULTY = "EMP042";
    private static final String    STUDENT = "2024CS045";

    public static void main(String[] args) {
        BookingServiceTest t = new BookingServiceTest();
        t.testSuccessfulBooking();
        t.testConflictDetected();
        t.testOccupiedVsBookedStatus();
        t.testCancelBooking();
        t.testRoomAvailableAfterCancel();
        t.testInvalidFloorThrows();
        t.testInvalidRoomThrows();
        t.testEndTimeIsAlwaysStartPlusOneHour();
        System.out.println("\nAll BookingServiceTest tests passed.");
    }

    private ApplicationContext ctx() { return new ApplicationContext(); }

    private BookingRequestDTO req(String user, String floor, String room, int startH) {
        return new BookingRequestDTO(user, floor, room, TODAY,
                LocalTime.of(startH, 0), "Meeting");
    }

    private static void ok(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAIL: " + msg);
        System.out.println("  OK  " + msg);
    }

    void testSuccessfulBooking() {
        System.out.println("testSuccessfulBooking");
        var b = ctx().getBookingController().createBooking(req(FACULTY, "F1", "101", 9));
        ok(b != null,                                     "booking returned");
        ok(b.getRoomNumber().equals("101"),               "correct room number");
        ok(b.getRollOrEmpNumber().equals(FACULTY),        "correct employee number");
        ok(b.getStatus() == Booking.BookingStatus.CONFIRMED, "status CONFIRMED");
        ok(b.getEndTime().equals(LocalTime.of(10, 0)),    "end = start + 1h");
    }

    void testConflictDetected() {
        System.out.println("testConflictDetected");
        var c = ctx();
        c.getBookingController().createBooking(req(FACULTY, "F1", "101", 10));
        boolean threw = false;
        try {
            c.getBookingController().createBooking(req(STUDENT, "F1", "101", 10));
        } catch (BookingConflictException e) { threw = true; }
        ok(threw, "conflict thrown for same slot");
    }

    void testOccupiedVsBookedStatus() {
        System.out.println("testOccupiedVsBookedStatus");
        var c = ctx();
        c.getBookingController().createBooking(req(FACULTY, "F1", "101", 10));
        LocalTime start = LocalTime.of(10, 0);

        // Faculty sees yellow
        var r101f = getRoom(c, "F1", TODAY, start, FACULTY, "101");
        ok(r101f.getStatus() == RoomStatus.BOOKED,    "faculty sees BOOKED");
        ok(r101f.getColour().equals("#FFC107"),        "faculty sees yellow");

        // Student sees red
        var r101s = getRoom(c, "F1", TODAY, start, STUDENT, "101");
        ok(r101s.getStatus() == RoomStatus.OCCUPIED,  "student sees OCCUPIED");
        ok(r101s.getColour().equals("#F44336"),        "student sees red");

        // Other rooms are white
        var r102 = getRoom(c, "F1", TODAY, start, FACULTY, "102");
        ok(r102.getStatus() == RoomStatus.AVAILABLE,  "room 102 is available");
        ok(r102.getColour().equals("#FFFFFF"),         "room 102 is white");
    }

    void testCancelBooking() {
        System.out.println("testCancelBooking");
        var c = ctx();
        var b = c.getBookingController().createBooking(req(FACULTY, "F1", "101", 9));
        var cancelled = c.getBookingController().cancelBooking(b.getId(), FACULTY);
        ok(cancelled.getStatus() == Booking.BookingStatus.CANCELLED, "status CANCELLED");
    }

    void testRoomAvailableAfterCancel() {
        System.out.println("testRoomAvailableAfterCancel");
        var c = ctx();
        var b = c.getBookingController().createBooking(req(FACULTY, "F1", "101", 9));
        c.getBookingController().cancelBooking(b.getId(), FACULTY);
        var r = getRoom(c, "F1", TODAY, LocalTime.of(9, 0), FACULTY, "101");
        ok(r.getStatus() == RoomStatus.AVAILABLE, "room 101 available after cancel");
    }

    void testInvalidFloorThrows() {
        System.out.println("testInvalidFloorThrows");
        boolean threw = false;
        try { ctx().getBookingController().createBooking(req(FACULTY, "F9", "101", 9)); }
        catch (ResourceNotFoundException e) { threw = true; }
        ok(threw, "ResourceNotFoundException for unknown floor");
    }

    void testInvalidRoomThrows() {
        System.out.println("testInvalidRoomThrows");
        boolean threw = false;
        try { ctx().getBookingController().createBooking(req(FACULTY, "F1", "999", 9)); }
        catch (ResourceNotFoundException e) { threw = true; }
        ok(threw, "ResourceNotFoundException for room not on floor");
    }

    void testEndTimeIsAlwaysStartPlusOneHour() {
        System.out.println("testEndTimeIsAlwaysStartPlusOneHour");
        var req = req(FACULTY, "F1", "101", 14);
        ok(req.getEndTime().equals(LocalTime.of(15, 0)), "endTime = 14:00 + 1h = 15:00");
        var b = ctx().getBookingController().createBooking(req);
        ok(b.getEndTime().equals(LocalTime.of(15, 0)), "saved booking end = 15:00");
    }

    private RoomStatusDTO getRoom(ApplicationContext c, String floor,
                                   LocalDate date, LocalTime start,
                                   String user, String roomNum) {
        return c.getRoomController()
                .getFloorMapStatus(floor, date, start, user)
                .stream()
                .filter(r -> r.getRoomNumber().equals(roomNum))
                .findFirst().orElseThrow();
    }
}
