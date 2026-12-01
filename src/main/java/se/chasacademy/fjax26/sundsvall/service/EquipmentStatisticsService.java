package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EquipmentStatisticsService {
    private final BookingService bookingService;
    private final EquipmentService equipmentService;

    public EquipmentStatisticsService(BookingService bookingService, EquipmentService equipmentService) {
        this.bookingService = Objects.requireNonNull(bookingService, "bookingService cannot be null");
        this.equipmentService = Objects.requireNonNull(equipmentService, "equipmentService cannot be null");
    }


    public Map<UUID, Long> getUsageCountByEquipment() {
        return getBorrowedOrReturnedBookings().stream()
                .flatMap(booking -> booking.itemIds().stream())
                .collect(Collectors.groupingBy(
                        itemId -> itemId,
                        Collectors.counting()
                ));
    }

    public List<Equipment> groupEquipmentByUsage(List<Equipment> eqList) {
        Objects.requireNonNull(eqList, "eqList cannot be null");
        Map<UUID, Long> usageCounts = getUsageCountByEquipment();

        return eqList.stream()
                .sorted(Comparator.comparingLong((Equipment e) -> usageCountOf(e, usageCounts)).reversed())
                .toList();
    }

    public Map<String, Long> getItemUsageCountByCategory() {
        return getBorrowedOrReturnedBookings().stream()
                .flatMap(booking -> booking.itemIds().stream())
                .map(equipmentService::getEquipmentById)
                .collect(Collectors.groupingBy(
                        Equipment::getCategory,
                        Collectors.counting()
                ));
    }

    public Map<UUID, Long> countBookingsPerItem(
            LocalDateTime from,
            LocalDateTime to) {

        Objects.requireNonNull(from, "from cannot be null");
        Objects.requireNonNull(to, "to cannot be null");

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from cannot be after to");
        }
        return bookingService.getAll().stream()
                .filter(booking -> booking.status() != BookingStatus.CANCELED)
                .filter(booking -> overlapsPeriod(booking, from, to))
                .flatMap(booking -> booking.itemIds().stream())
                .collect(Collectors.groupingBy(
                        itemId -> itemId,
                        Collectors.counting()));
    }

    public Optional<Equipment> findMostBookedItem(Map<UUID, Long> counts) {
        Objects.requireNonNull(counts, "counts cannot be null");
        if (counts.isEmpty()) {
            return Optional.empty();
        }
        return equipmentService.getAll().stream()
                .filter(e -> counts.containsKey(e.getId()))
                .max(Comparator.comparingLong((Equipment e) -> counts.get(e.getId()))
                        .thenComparing(Equipment::getName, Comparator.reverseOrder()));
    }

    public List<Equipment> findItemsWithNoBookings(Map<UUID, Long> counts) {
        Objects.requireNonNull(counts, "counts cannot be null");
        return equipmentService.getAll().stream()
                .filter(e -> !counts.containsKey(e.getId()))
                .sorted(Comparator.comparing(Equipment::getName))
                .toList();
    }

    public String getFormattedMostUsedEquipment(List<Equipment> eqList, int limit) {
        Objects.requireNonNull(eqList, "Equipment list cannot be null");

        if (eqList.isEmpty()) {
            return "No equipment available for listing";
        }

        Map<UUID, Long> usageCounts = getUsageCountByEquipment();

        return groupEquipmentByUsage(eqList).stream()
                .map(eq -> String.format("%s (%d st)", eq.getName(), usageCountOf(eq, usageCounts)))
                .limit(limit)
                .collect(Collectors.joining("\n"));
    }


    //-----------------Hjälpmetoder-----------------
    List<Booking> getBorrowedOrReturnedBookings() {
        return bookingService.getAll()
                .stream()
                .filter(booking -> booking.status() == BookingStatus.BORROWED
                        || booking.status() == BookingStatus.RETURNED)
                .toList();
    }

    static boolean overlapsPeriod(Booking booking, LocalDateTime from, LocalDateTime to) {
        return booking.bookingDate().isBefore(to)
                && booking.dueDate().isAfter(from);
    }

    private static long usageCountOf(Equipment equipment, Map<UUID, Long> usageCounts) {
        return usageCounts.getOrDefault(equipment.getId(), 0L);
    }
}
