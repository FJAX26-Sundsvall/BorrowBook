package se.chasacademy.fjax26.sundsvall.presentation;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentStatisticsPrinterTest {

    LocalDate defaultDate = LocalDate.of(1970, 1, 1);

    @Test
    void shouldDisplayEquipmentNameAndUsageCount() {
        // Arrange
        EquipmentStatisticsPrinter printer = new EquipmentStatisticsPrinter();

        UUID equipmentId = UUID.randomUUID();
        Equipment equipment = new Equipment(
                equipmentId,
                "Football",
                "A regular football",
                "BALL",
                "Adidas",
                "Stadium",
                Map.of(),
                defaultDate,
                12

        );

        Map<UUID, Long> usageCount = Map.of(equipmentId, 3L);
        List<Equipment> equipmentList = List.of(equipment);

        //Act
        String result = printer.formatStatistics(equipmentList, usageCount);
        //Assert
        assertTrue(result.contains("Football"));
        assertTrue(result.contains("3"));
    }

    @Test
    void shouldDisplayEquipmentSortedByMostUsed() {
        // Arrange
        EquipmentStatisticsPrinter printer = new EquipmentStatisticsPrinter();

        UUID footballId = UUID.randomUUID();
        UUID guitarId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();

        Equipment football = new Equipment(
                UUID.randomUUID(),
                "Football",
                "A regular football",
                "BALL",
                "Adidas",
                "Stadium",
                Map.of(),
                defaultDate,
                12
        );

        Equipment guitar = new Equipment(
                guitarId,
                "Guitar",
                "Electric guitar",
                "MUSIC_INSTRUMENTS",
                "Gibson",
                "Thomann",
                Map.of(),
                defaultDate,
                12
        );

        Equipment car = new Equipment(
                carId,
                "Car",
                "Regular car",
                "VEHICLE",
                "Volvo",
                "Volvo Cars",
                Map.of(),
                defaultDate,
                12
        );

        List<Equipment> equipmentList = List.of(
                football,
                guitar,
                car
        );

        Map<UUID, Long> usageCounts = Map.of(
                footballId, 1L,
                guitarId, 5L,
                carId, 3L
        );

        // Act
        String result = printer.formatStatistics(equipmentList, usageCounts);

        // Assert
        assertTrue(result.indexOf("Guitar") < result.indexOf("Car"));
        assertTrue(result.indexOf("Car") < result.indexOf("Football"));
    }
}