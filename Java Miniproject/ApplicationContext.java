package com.meetingscheduler;

import com.meetingscheduler.controller.BookingController;
import com.meetingscheduler.controller.FloorController;
import com.meetingscheduler.controller.RoomController;
import com.meetingscheduler.repository.BookingRepository;
import com.meetingscheduler.repository.FloorRepository;
import com.meetingscheduler.repository.InMemoryBookingRepository;
import com.meetingscheduler.repository.InMemoryFloorRepository;
import com.meetingscheduler.service.BookingService;
import com.meetingscheduler.service.FloorService;
import com.meetingscheduler.service.RoomService;
import com.meetingscheduler.util.DataSeeder;

public class ApplicationContext {
    private final BookingRepository bookingRepository;
    private final FloorRepository floorRepository;
    private final BookingService bookingService;
    private final FloorService floorService;
    private final RoomService roomService;
    private final BookingController bookingController;
    private final FloorController floorController;
    private final RoomController roomController;

    public ApplicationContext() {
        this.bookingRepository = new InMemoryBookingRepository();
        this.floorRepository = new InMemoryFloorRepository();

        this.bookingService = new BookingService(bookingRepository, floorRepository);
        this.floorService = new FloorService(floorRepository);
        this.roomService = new RoomService(floorRepository, bookingRepository);

        this.bookingController = new BookingController(bookingService);
        this.floorController = new FloorController(floorService);
        this.roomController = new RoomController(roomService);

        new DataSeeder(floorRepository).seed();
    }

    public BookingController getBookingController() { return bookingController; }
    public FloorController getFloorController() { return floorController; }
    public RoomController getRoomController() { return roomController; }

    public BookingService getBookingService() { return bookingService; }
    public FloorService getFloorService() { return floorService; }
    public RoomService getRoomService() { return roomService; }
}