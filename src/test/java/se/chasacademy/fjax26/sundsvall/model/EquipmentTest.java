
package se.chasacademy.fjax26.sundsvall.model;

import org.junit.jupiter.api.Test;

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
                null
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
                null
        );
        equipment.setStatus(EquipmentStatus.BOOKED);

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
                null
        );
        equipment.setStatus(EquipmentStatus.BOOKED);
        equipment.setStatus(EquipmentStatus.AVAILABLE);

        // Act
        String result = equipment.toString();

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
                null
        );

        // Act
        String result = equipment.getDescription();

        // Assert
        assertEquals("Just a regular football", result);
    }

    @Test
    void getDescriptionShouldReturnErrorMessageWhenNoDescription() {
        //Arrange & Act & Assert
        assertThrows(NullPointerException.class, () -> new Equipment(
                UUID.randomUUID(),
                "Football",
                null,
                "BALL",
                null,
                null,
                null
        ));
    }
}
