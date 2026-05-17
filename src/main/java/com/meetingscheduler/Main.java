package com.meetingscheduler;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.meetingscheduler.dto.BookingRequestDTO;
import com.meetingscheduler.model.Booking;
import com.meetingscheduler.model.TimeSlot;

public class Main {
    public static void main(String[] args) {
        ApplicationContext ctx = new ApplicationContext();

        System.out.println("==============================================");
        System.out.println("  College Meeting Scheduling System – Demo");
        System.out.println("==============================================\n");

        System.out.println("Step 1: Building floors");
        ctx.getFloorController().getAllFloors().forEach(f ->
                System.out.println("  " + f.getId() + " – " + f.getName() +
                        "  (" + f.getRooms().size() + " rooms)"));

        System.out.println("\nStep 2: Available 1-hour time slots");
        List<TimeSlot> slots = ctx.getRoomController().getTimeSlots();
        slots.forEach(s -> System.out.println("  " + s.getLabel()));

        LocalDate today = LocalDate.now();
        System.out.println("\nStep 3: Book room 101 on Floor 1 at 10:00 by EMP042");
        BookingRequestDTO req = new BookingRequestDTO(
                "EMP042", "F1", "101", today, LocalTime.of(10, 0), "Staff Meeting");
        Booking booking = ctx.getBookingController().createBooking(req);
        System.out.println("  Booking created: " + booking.getId());
        System.out.println("  " + booking.getTitle() + " | " +
                booking.getStartTime() + "-" + booking.getEndTime() +
                " | by " + booking.getRollOrEmpNumber());

        System.out.println("\nStep 4: Floor 1 map at 10:00 – viewed by EMP042");
        printMap(ctx, "F1", today, LocalTime.of(10, 0), "EMP042");

        System.out.println("\nStep 5: Same slot – viewed by 2024CS045");
        printMap(ctx, "F1", today, LocalTime.of(10, 0), "2024CS045");

        System.out.println("\nStep 6: 2024CS045 tries to book room 101 at 10:00 (expect conflict)");
        try {
            ctx.getBookingController().createBooking(new BookingRequestDTO(
                    "2024CS045", "F1", "101", today,
                    LocalTime.of(10, 0), "Project Discussion"));
            System.out.println("  ERROR: No conflict thrown!");
        } catch (com.meetingscheduler.exception.BookingConflictException e) {
            System.out.println("  Conflict caught: " + e.getMessage());
        }

        System.out.println("\nStep 7: EMP042 cancels the booking");
        Booking cancelled = ctx.getBookingController()
                .cancelBooking(booking.getId(), "EMP042");
        System.out.println("  Status: " + cancelled.getStatus());

        System.out.println("\nStep 8: Floor 1 map after cancellation");
        printMap(ctx, "F1", today, LocalTime.of(10, 0), "EMP042");

        System.out.println("\n==============================================");
        System.out.println("  All steps completed successfully.");
        System.out.println("==============================================");
    }

    private static void printMap(ApplicationContext ctx,
                                 String floorId, LocalDate date,
                                 LocalTime start, String user) {
        ctx.getRoomController()
           .getFloorMapStatus(floorId, date, start, user)
           .forEach(r -> System.out.printf(
                "  Room %-5s  status=%-10s  colour=%s%n",
                r.getRoomNumber(), r.getStatus(), r.getColour()));
    }
}