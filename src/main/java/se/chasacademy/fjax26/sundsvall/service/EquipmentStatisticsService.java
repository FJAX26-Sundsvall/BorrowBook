package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/// Read-only statistics derived from booking history, such as how often each piece of equipment
/// or category has been borrowed.
///
/// Only bookings with status `BORROWED` or `RETURNED` count as usage; `PENDING` and `CANCELED` are ignored.
public class EquipmentStatisticsService {
    private final BookingRepository bookingRepository;
    private final EquipmentService equipmentService;

    /// Creates a new statistics service.
    ///
    /// @param bookingRepository Source of booking history.
    /// @param equipmentService  Used to resolve equipment categories.
    public EquipmentStatisticsService(BookingRepository bookingRepository, EquipmentService equipmentService) {
        this.bookingRepository = bookingRepository;
        this.equipmentService = equipmentService;
    }

    /// Counts how many times each piece of equipment has been borrowed.
    ///
    /// @return Map from equipment ID to number of `BORROWED`/`RETURNED` bookings.
    ///         Equipment that has never been borrowed is absent from the map.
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

    /// Sorts the given equipment by usage count, most borrowed first.
    ///
    /// Equipment without any recorded usage is treated as having a count of 0.
    ///
    /// @param eqList Equipment to sort; the list itself is not modified.
    /// @return New list sorted by usage count descending.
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

    /// Counts borrowed bookings per equipment category.
    ///
    /// @return Map from category ID to number of `BORROWED`/`RETURNED` bookings for equipment in that category.
    /// @throws NullPointerException if a booking refers to equipment that no longer exists.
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
}
