package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentNotFoundException;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.util.DateFormatter;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReportService {
    private final BookingService bookingService;
    private final EquipmentService equipmentService;

    public ReportService(BookingService bookingService, EquipmentService equipmentService) {
        this.bookingService = Objects.requireNonNull(bookingService, "bookingService cannot be null");
        this.equipmentService = Objects.requireNonNull(equipmentService, "equipmentService cannot be null");
    }

    private String formatBooking(Booking booking) {
        String bookingDetails = String.format(" (%s, due %s)", booking.status(), DateFormatter.DATE_FORMATTER.format(booking.dueDate()));
        return booking.itemIds().stream()
                .map(this::resolveEquipmentName)
                .map(name -> name + bookingDetails)
                .collect(Collectors.joining("\n"));
    }

    public String getActiveBookingsReport() {
        return bookingService.getAllActiveBookings()
                .stream()
                .sorted(Comparator.comparing(Booking::dueDate))
                .map(this::formatBooking)
                .collect(Collectors.joining(", ", "Active bookings: [", "]"));
    }

    public String getReturnedBookingsReport(){
        return bookingService.getAll()
                .stream()
                .filter(booking -> booking.status() == BookingStatus.RETURNED)
                .sorted(Comparator.comparing(Booking::dueDate))
                .map(this::formatBooking)
                .collect(Collectors.joining(", ", "Returned bookings: [", "]"));
    }

    private String resolveEquipmentName(UUID id) {
        try {
            return equipmentService.getEquipmentById(id).getName();
        } catch (EquipmentNotFoundException e) {
            return "Unknown equipment";
        }
    }
}