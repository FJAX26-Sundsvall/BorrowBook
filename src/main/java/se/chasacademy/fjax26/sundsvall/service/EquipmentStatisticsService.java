package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class EquipmentStatisticsService {
    private final BookingService bookingService;
    private final EquipmentService equipmentService;

    public EquipmentStatisticsService(BookingService bookingService, EquipmentService equipmentService) {
        this.bookingService = Objects.requireNonNull(bookingService, "bookingService cannot be null");
        this.equipmentService = Objects.requireNonNull(equipmentService, "equipmentService cannot be null");
    }


    public Map<UUID, Long> getUsageCountByEquipment() {
        return Map.copyOf(getBorrowedOrReturnedBookings().stream()
                .flatMap(booking -> booking.itemIds().stream())
                .collect(Collectors.groupingBy(
                        itemId -> itemId,
                        Collectors.counting()
                )));
    }

    public List<Equipment> groupEquipmentByUsage(List<Equipment> eqList) {
        Objects.requireNonNull(eqList, "eqList cannot be null");
        Map<UUID, Long> usageCounts = getUsageCountByEquipment();

        return List.copyOf(eqList.stream()
                .sorted(Comparator.comparingLong((Equipment e) -> usageCountOf(e, usageCounts)).reversed())
                .toList());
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
        return List.copyOf(equipmentService.getAll().stream()
                .filter(e -> !counts.containsKey(e.getId()))
                .sorted(Comparator.comparing(Equipment::getName))
                .toList());
    }

    public List<Equipment> getUserEquipmentRecommendations(UUID userId, Integer notBorrowedInDays) {
        Objects.requireNonNull(userId, "userId cannot be null");
        if (notBorrowedInDays != null && notBorrowedInDays < 0) {
            throw new IllegalArgumentException("Value of days cannot be negative");
        }

        int maxRecommendationsPerFilter = 3;
        Predicate<Equipment> notRetiredOrInMaintenance = e -> !(e.status().equals(EquipmentStatus.RETIRED)
                || e.status().equals(EquipmentStatus.MAINTENANCE));

        List<Equipment> equipments = List.copyOf(equipmentService.getAll());

        // Alla bokningar som user gjort
        List<Booking> bookingsByUserId = getBorrowedOrReturnedBookings().stream()
                .filter(b -> b.customerId().equals(userId))
                .toList();

        // Alla Equipment som lånats av user
        List<Equipment> allEquipmentsBorrowedByUser = bookingsByUserId.stream()
                .flatMap(b -> b.itemIds().stream())
                .map(equipmentService::getEquipmentById)
                .toList();


        // == Olika filtrering == //

        // Lista med equipment i samma kategori som inte lånats
        List<Equipment> equipmentNotBorrowedInSameCategory = equipments.stream()
                .filter(e -> allEquipmentsBorrowedByUser.stream().anyMatch(e2 -> e.categoryId().equals(e2.categoryId())))
                .filter(e -> allEquipmentsBorrowedByUser.stream().noneMatch(e::equals))
                .filter(notRetiredOrInMaintenance)
                .distinct()
                .limit(maxRecommendationsPerFilter)
                .toList();

        List<Equipment> userEquipmentRecommendations = new ArrayList<>(equipmentNotBorrowedInSameCategory);


        if (notBorrowedInDays != null) {
            LocalDateTime notBorrowedSince = LocalDate.now().minusDays(notBorrowedInDays).atStartOfDay();

            // Lista av equipment som lånats tidigare men inte lånats igen inom range
            List<Equipment> equipmentsNotBorrowedAgainInRange = allEquipmentsBorrowedByUser.stream()
                    .filter(e -> bookingsByUserId.stream()
                            .filter(b -> b.itemIds().contains(e.id()))
                            .noneMatch(b -> b.dueDate()
                                    .isAfter(notBorrowedSince)))
                    .filter(notRetiredOrInMaintenance)
                    .distinct()
                    .limit(maxRecommendationsPerFilter)
                    .toList();


            userEquipmentRecommendations.addAll(equipmentsNotBorrowedAgainInRange);
        }

        return List.copyOf(userEquipmentRecommendations);
    }

    //-----------------Hjälpmetoder-----------------
    List<Booking> getBorrowedOrReturnedBookings() {
        return List.copyOf(bookingService.getAll()
                .stream()
                .filter(booking -> booking.status() == BookingStatus.BORROWED
                        || booking.status() == BookingStatus.RETURNED)
                .toList());
    }

    static boolean overlapsPeriod(Booking booking, LocalDateTime from, LocalDateTime to) {
        return booking.bookingDate().isBefore(to)
                && booking.dueDate().isAfter(from);
    }

    private static long usageCountOf(Equipment equipment, Map<UUID, Long> usageCounts) {
        return usageCounts.getOrDefault(equipment.getId(), 0L);
    }
}
