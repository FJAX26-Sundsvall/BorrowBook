
package se.chasacademy.fjax26.sundsvall.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentTest {

    @Test
    void newEquipmentShouldDisplayAsAvailable() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL"
        );

        // Act
        String result = equipment.toString();

        // Assert
        assertTrue(result.contains("Availability: Available"));
    }

    @Test
    void unavailableEquipmentShouldDisplayAsUnavailable() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL"
        );
        equipment.setAvailable(false);

        // Act
        String result = equipment.toString();

        // Assert
        assertTrue(result.contains("Availability: Unavailable"));
    }

    @Test
    void equipmentShouldDisplayAsAvailableAgain() {
        // Arrange
        Equipment equipment = new Equipment(
                UUID.randomUUID(),
                "Football",
                "Just a regular football",
                "BALL"
        );
        equipment.setAvailable(false);
        equipment.setAvailable(true);

        // Act
        String result = equipment.toString();

        // Assert
        assertTrue(result.contains("Availability: Available"));
    }
}
