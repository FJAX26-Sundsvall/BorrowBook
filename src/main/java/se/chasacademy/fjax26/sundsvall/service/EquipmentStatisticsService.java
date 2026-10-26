package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class EquipmentStatisticsService {
    private final BookingRepository bookingRepository;

    public EquipmentStatisticsService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    public Map<UUID, Long> getUsageCountByEquipment() {
        return bookingRepository.findAll()
                .stream()
                .filter(booking -> booking.status() == BookingStatus.BORROWED
                        || booking.status() == BookingStatus.RETURNED)
                .collect(Collectors.groupingBy(
                        Booking::itemId,
                        Collectors.counting()
                ));
    }
}
