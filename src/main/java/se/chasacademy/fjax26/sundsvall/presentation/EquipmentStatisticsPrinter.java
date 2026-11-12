package se.chasacademy.fjax26.sundsvall.presentation;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/// Formats equipment usage statistics as plain text for console output.
public class EquipmentStatisticsPrinter {

    /// Renders one line per piece of equipment, most borrowed first.
    ///
    /// Each line has the form `<name> - <count> loans` followed by a newline.
    /// Equipment missing from `usageCounts` is shown with a count of 0.
    ///
    /// @param equipment   Equipment to include.
    /// @param usageCounts Map from equipment ID to number of loans.
    /// @return Multi-line string; empty if the equipment list is empty.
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