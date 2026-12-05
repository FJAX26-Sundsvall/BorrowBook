package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentUnavailableException;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingRuleTest {
    LocalDate defaultDate = LocalDate.of(1970, 1, 1);

    private Equipment createEquipment() {
        return new Equipment(
                UUID.randomUUID(), "Football", "A regular football", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12
        );
    }

    private User createUser() {
        return new User(UUID.randomUUID(), "johndoe", "johndoe@example.com", UserRole.MEMBER);
    }

    @Test
    void ruleCheckShouldDoNothingWhenConditionPasses() {
        // Arrange
        BookingRule rule = new BookingRule(
                (_, _) -> true,
                (_, _) -> new IllegalStateException("should not be thrown")
        );

        // Act
        Executable act = () -> rule.ruleCheck(createEquipment(), createUser());

        // Assert
        assertDoesNotThrow(act);
    }

    @Test
    void ruleCheckShouldThrowSuppliedExceptionWhenConditionFails() {
        // Arrange
        BookingRule rule = new BookingRule(
                (_, _) -> false,
                (equipment, _) -> new EquipmentUnavailableException(equipment.getId())
        );

        Equipment equipment = createEquipment();
        Executable act = () -> rule.ruleCheck(equipment, createUser());

        // Act
        EquipmentUnavailableException thrown = assertThrows(EquipmentUnavailableException.class, act);

        // Assert
        assertEquals("Equipment is not available for booking. ID: " + equipment.getId(), thrown.getMessage());
    }

    @Test
    void ruleCheckShouldPassEquipmentAndUserToExceptionFactory() {
        // Arrange
        Equipment equipment = createEquipment();
        User user = createUser();
        BookingRule rule = new BookingRule(
                (_, _) -> false,
                (e, u) -> new IllegalStateException(e.getName() + " cannot be booked by " + u.getName())
        );
        Executable act = () -> rule.ruleCheck(equipment, user);

        // Act
        IllegalStateException thrown = assertThrows(IllegalStateException.class, act);

        // Assert
        assertEquals("Football cannot be booked by johndoe", thrown.getMessage());
    }
}
