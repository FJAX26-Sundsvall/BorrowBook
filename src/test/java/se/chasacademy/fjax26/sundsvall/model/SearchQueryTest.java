package se.chasacademy.fjax26.sundsvall.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SearchQueryTest {

    @Test
    void shouldThrowExceptionWhenSearchTermIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> new SearchQuery(EquipmentSearchFields.NAME, null, true));
    }

    @Test
    void shouldThrowExceptionWhenSearchFieldIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> new SearchQuery(null, "football", true));
    }
}
