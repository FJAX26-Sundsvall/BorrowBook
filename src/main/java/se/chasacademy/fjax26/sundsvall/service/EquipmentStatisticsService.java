package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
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
}
