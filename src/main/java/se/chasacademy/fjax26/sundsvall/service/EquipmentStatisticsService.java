package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EquipmentStatisticsService {
    private final BookingRepository bookingRepository;
    private final EquipmentService equipmentService;

    public EquipmentStatisticsService(BookingRepository bookingRepository, EquipmentService equipmentService) {
        this.bookingRepository = bookingRepository;
        this.equipmentService = equipmentService;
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

    public List<Equipment> groupEquipmentByUsage(List<Equipment> eqList){
        Map<UUID, Long> usageCountMap = getUsageCountByEquipment();

        return eqList.stream()
                .sorted((eq1, eq2) -> {
                    long count1 = usageCountMap.getOrDefault(eq1.getId(), 0L);
                    long count2 = usageCountMap.getOrDefault(eq2.getId(), 0L);
                    return Long.compare(count2, count1); // Sort in descending order
                })
                .toList();
    }

    public Map<String, Long> getBookingsCountByCategory() {
        return bookingRepository.findAll()
                .stream()
                .filter(booking -> booking.status() == BookingStatus.BORROWED
                        || booking.status() == BookingStatus.RETURNED)
                .collect(Collectors.groupingBy(
                        b -> equipmentService.getEquipmentById(b.itemId()).getCategory(),
                        Collectors.counting()
                ));
    }

    public Map<UUID, Long> countBookingsPerItem(LocalDateTime from, LocalDateTime to) {
        Objects.requireNonNull(from, "from cannot be null");
        Objects.requireNonNull(to, "to cannot be null");
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from cannot be after to");
        }
        return bookingRepository.findAll().stream()
                .filter(b -> b.status() != BookingStatus.CANCELED)
                .filter(b -> b.bookingDate().isBefore(to) && b.dueDate().isAfter(from))
                .collect(Collectors.groupingBy(Booking::itemId, Collectors.counting()));
    }

    public Optional<Equipment> findMostBookedItem(Map<UUID, Long> counts) {
        return equipmentService.getAll().stream()
                .filter(e -> counts.containsKey(e.getId()))
                .max(Comparator.comparingLong((Equipment e) -> counts.get(e.getId()))
                        .thenComparing(Equipment::getName, Comparator.reverseOrder()));
    }

    public List<Equipment> findItemsWithNoBookings(Map<UUID, Long> counts) {
        return equipmentService.getAll().stream()
                .filter(e -> !counts.containsKey(e.getId()))
                .sorted(Comparator.comparing(Equipment::getName))
                .toList();
    }
}
