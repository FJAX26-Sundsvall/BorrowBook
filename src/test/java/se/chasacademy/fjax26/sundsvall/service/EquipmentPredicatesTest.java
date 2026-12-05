package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentPredicatesTest {

    private final Equipment football = new Equipment(
            UUID.randomUUID(), "Football", "Round",
            "SPORT", "Adidas", null, null, LocalDate.of(1970, 1, 1), 12
    );

    @Test
    void nameContainsShouldMatchPartOfNameIgnoringCase() {
        //Act & Assert
        assertTrue(EquipmentPredicates.nameContains("FOOT").test(football));
        assertTrue(EquipmentPredicates.nameContains("ball").test(football));
    }

    @Test
    void nameContainsShouldNotMatchWhenNameDiffers() {
        //Act & Assert
        assertFalse(EquipmentPredicates.nameContains("Guitar").test(football));
    }

    @Test
    void containsPredicatesShouldNotMatchWhenQueryIsNull() {
        //Act & Assert
        assertFalse(EquipmentPredicates.nameContains(null).test(football));
        assertFalse(EquipmentPredicates.categoryContains(null).test(football));
        assertFalse(EquipmentPredicates.manufacturerContains(null).test(football));
    }

    @Test
    void nameFilterShouldMatchEverythingWhenQueryIsNullOrBlank() {
        //Act & Assert
        assertTrue(EquipmentPredicates.nameFilter(null).test(football));
        assertTrue(EquipmentPredicates.nameFilter("").test(football));
        assertTrue(EquipmentPredicates.nameFilter("   ").test(football));
    }

    @Test
    void categoryFilterShouldMatchEverythingWhenQueryIsNullOrBlank() {
        //Act & Assert
        assertTrue(EquipmentPredicates.categoryFilter(null).test(football));
        assertTrue(EquipmentPredicates.categoryFilter("   ").test(football));
    }

    @Test
    void filterShouldStillFilterWhenQueryHasText() {
        //Act & Assert
        assertTrue(EquipmentPredicates.categoryFilter("sport").test(football));
        assertFalse(EquipmentPredicates.categoryFilter("music").test(football));
    }

    @Test
    void warrantyExpiredShouldReturnTrueOnlyWhenWarrantyHasPassedReferenceDate() {
        // Arrange (Purchased 1970-01-01 + 12 months = expires 1971-01-01)
        LocalDate beforeExpiration = LocalDate.of(1971, 1, 1);
        LocalDate afterExpiration = LocalDate.of(1971, 1, 2);

        // Act & Assert
        assertFalse(EquipmentPredicates.warrantyExpired(beforeExpiration).test(football));
        assertTrue(EquipmentPredicates.warrantyExpired(afterExpiration).test(football));
    }

    @Test
    void isActiveInServiceShouldReturnTrueForActiveStatuses() {
        // Arrange
        Equipment available = football.withStatus(EquipmentStatus.AVAILABLE);
        Equipment booked = football.withStatus(EquipmentStatus.BOOKED);
        Equipment maintenance = football.withStatus(EquipmentStatus.MAINTENANCE);

        // Act & Assert
        assertTrue(EquipmentPredicates.isActiveInService().test(available));
        assertTrue(EquipmentPredicates.isActiveInService().test(booked));
        assertTrue(EquipmentPredicates.isActiveInService().test(maintenance));
    }

    @Test
    void isActiveInServiceShouldReturnFalseForDecommissionedAndRetired() {
        // Arrange
        Equipment decommissioned = football.withStatus(EquipmentStatus.DECOMMISSIONED);
        Equipment retired = football.withStatus(EquipmentStatus.RETIRED);

        // Act & Assert
        assertFalse(EquipmentPredicates.isActiveInService().test(decommissioned));
        assertFalse(EquipmentPredicates.isActiveInService().test(retired));
    }
}