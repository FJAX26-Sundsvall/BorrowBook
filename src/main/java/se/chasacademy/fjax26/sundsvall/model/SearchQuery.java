package se.chasacademy.fjax26.sundsvall.model;

import java.util.Objects;

public record SearchQuery(EquipmentSearchFields searchField, String queryTerm, boolean include) {
    public SearchQuery {
        Objects.requireNonNull(searchField, "searchField cannot be null");
        Objects.requireNonNull(queryTerm, "queryTerm cannot be null");
    }
}
