package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.util.DateFormatter;

import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;

public class ReportService {
    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;

    public ReportService(BookingRepository bookingRepository, EquipmentRepository equipmentRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository, "bookingRepository cannot be null");
        this.equipmentRepository = Objects.requireNonNull(equipmentRepository, "equipmentRepository cannot be null");
    }

    private String formatBooking(Booking booking) {
        String equipmentName = equipmentRepository.findById(booking.itemId())
                .map(Equipment::getName)
                .orElse("Unknown equipment");
        return equipmentName + " (" + booking.status() + ", due " + DateFormatter.DATE_FORMATTER.format(booking.dueDate()) + ")";
    }

    public String getActiveBookingsReport() {
        return bookingRepository.findAllActive()
                .stream()
                .sorted(Comparator.comparing(Booking::dueDate))
                .map(this::formatBooking)
                .collect(Collectors.joining(", ", "Active bookings: [", "]"));
    }

    public String getReturnedBookingsReport(){
        return bookingRepository.findAll()
                .stream()
                .filter(booking -> booking.status() == BookingStatus.RETURNED)
                .sorted(Comparator.comparing(Booking::dueDate))
                .map(this::formatBooking)
                .collect(Collectors.joining(", ", "Returned bookings: [", "]"));
    }
}