
package se.chasacademy.fjax26.sundsvall.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EquipmentTest {

    @Test
    void newEquipmentShouldDisplayAsAvailable() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL",
                null,
                null,
                null,
                LocalDate.of(1970, 1, 1),
                12
        );

        // Act
        String result = equipment.toString();

        // Assert
        assertTrue(result.contains("Status: Available"));
    }

    @Test
    void unavailableEquipmentShouldDisplayAsUnavailable() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL",
                null,
                null,
                null,
                LocalDate.of(1970, 1, 1),
                12
        );

        equipment = equipment.withStatus(EquipmentStatus.MAINTENANCE);

        // Act
        String result = equipment.toString();

        // Assert
        assertFalse(result.contains("Status: Available"));
    }

    @Test
    void equipmentShouldDisplayAsAvailableAgain() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL",
                null,
                null,
                null,
                LocalDate.of(1970, 1, 1),
                12
        );
        equipment = equipment.withStatus(EquipmentStatus.MAINTENANCE);
        Equipment equipmentShouldBeAvailable = equipment.withStatus(EquipmentStatus.AVAILABLE);

        // Act
        String result = equipmentShouldBeAvailable.toString();

        // Assert
        assertTrue(result.contains("Status: Available"));
    }

    @Test
    void getDescriptionShouldReturnDescription() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL",
                null,
                null,
                null,
                LocalDate.of(1970, 1, 1),
                12
        );

        // Act
        String result = equipment.getDescription();

        // Assert
        assertEquals("Just a regular football", result);
    }

    @Test
    void shouldRejectNullDescription() {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                new Equipment(id, "Football", null, "BALL", null, null, null, LocalDate.of(1970, 1, 1), 12)
        );
    }

    @Test
    void constructorShouldThrowWhenWarrantyDurationIsNegative() {
        // Arrange
        UUID id = UUID.randomUUID();
        LocalDate purchaseDate = LocalDate.of(2025, 1, 1);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> new Equipment(id, "Drill", "Desc", "TOOLS", "Makita", "Ahlsell", Map.of(), purchaseDate, -1));
    }

    @Test
    void warrantyExpirationDateShouldCalculateCorrectDateWhenPurchaseDateIsPresent() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Drill", "Desc", "TOOLS", "Makita", "Ahlsell",
                Map.of(), LocalDate.of(2025, 1, 15), 24
        );

        // Act
        Optional<LocalDate> expirationDate = equipment.warrantyExpirationDate();

        // Assert
        assertTrue(expirationDate.isPresent());
        assertEquals(LocalDate.of(2027, 1, 15), expirationDate.get());
    }

    @Test
    void warrantyExpirationDateShouldReturnEmptyWhenPurchaseDateIsNull() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Drill", "Desc", "TOOLS", "Makita", "Ahlsell",
                Map.of(), null, 24
        );

        // Act
        Optional<LocalDate> expirationDate = equipment.warrantyExpirationDate();

        // Assert
        assertTrue(expirationDate.isEmpty());
    }

    @Test
    void isWarrantyExpiredShouldReturnFalseBeforeAndOnExpirationDate() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Drill", "Desc", "TOOLS", "Makita", "Ahlsell",
                Map.of(), LocalDate.of(2025, 1, 1), 12
        );

        // Act & Assert
        assertFalse(equipment.isWarrantyExpired(LocalDate.of(2025, 12, 31)));
        assertFalse(equipment.isWarrantyExpired(LocalDate.of(2026, 1, 1)));
    }

    @Test
    void isWarrantyExpiredShouldReturnTrueAfterExpirationDate() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Drill", "Desc", "TOOLS", "Makita", "Ahlsell",
                Map.of(), LocalDate.of(2025, 1, 1), 12
        );

        // Act
        boolean expired = equipment.isWarrantyExpired(LocalDate.of(2026, 1, 2));

        // Assert
        assertTrue(expired);
    }

    @Test
    void isWarrantyExpiredShouldReturnFalseWhenPurchaseDateIsUnknown() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Drill", "Desc", "TOOLS", "Makita", "Ahlsell",
                Map.of(), null, 12
        );

        // Act
        boolean expired = equipment.isWarrantyExpired(LocalDate.of(2030, 1, 1));

        // Assert
        assertFalse(expired);
    }

    @Test
    void withStatusShouldSupportDecommissioned() {
        // Arrange
        Equipment original = new Equipment(
                UUID.randomUUID(), "Drill", "Desc", "TOOLS", "Makita", "Ahlsell",
                Map.of(), EquipmentStatus.AVAILABLE, LocalDate.of(2025, 1, 1), 12
        );

        // Act
        Equipment decommissioned = original.withStatus(EquipmentStatus.DECOMMISSIONED);

        // Assert
        assertEquals(EquipmentStatus.DECOMMISSIONED, decommissioned.getStatus());
    }
}
