package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentNotAvailableException;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingRuleTest {

    private Equipment createEquipment() {
        return new Equipment(
                UUID.randomUUID(), "Football", "A regular football", "SPORT", null, null, null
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
                (_, _) -> new EquipmentNotAvailableException("boom")
        );
        Executable act = () -> rule.ruleCheck(createEquipment(), createUser());

        // Act
        EquipmentNotAvailableException thrown = assertThrows(EquipmentNotAvailableException.class, act);

        // Assert
        assertEquals("boom", thrown.getMessage());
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
