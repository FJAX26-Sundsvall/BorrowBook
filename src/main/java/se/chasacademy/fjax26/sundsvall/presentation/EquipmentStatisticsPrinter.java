package se.chasacademy.fjax26.sundsvall.presentation;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EquipmentStatisticsPrinter {

    public String formatStatistics(
            List<Equipment> equipment,
            Map<UUID, Long> usageCounts) {

        StringBuilder result = new StringBuilder();

        equipment.stream()
                .sorted(Comparator.comparingLong(
                        (Equipment item) -> usageCounts.getOrDefault(item.getId(), 0L)
                ).reversed())
                .forEach(item -> {
                    long usageCount = usageCounts.getOrDefault(item.getId(), 0L);

                    result.append(item.getName());
                    result.append(" - ");
                    result.append(usageCount);
                    result.append(" loans\n");
                });

        return result.toString();
    }
}