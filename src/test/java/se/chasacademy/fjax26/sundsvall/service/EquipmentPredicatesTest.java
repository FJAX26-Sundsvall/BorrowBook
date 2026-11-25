package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentPredicatesTest {

    private final Equipment football = new Equipment(
            UUID.randomUUID(), "Football", "Round",
            "SPORT", "Adidas", null, null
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
}