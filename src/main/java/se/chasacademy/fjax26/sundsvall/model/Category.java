package se.chasacademy.fjax26.sundsvall.model;

import se.chasacademy.fjax26.sundsvall.model.search.SearchableByCategory;
import se.chasacademy.fjax26.sundsvall.model.search.SearchableByName;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Category (
        String id,
        String displayName,
        UUID createdBy,
        List<AttributeDefinition> allowedAttributes
) implements SearchableByName, SearchableByCategory {

    public Category {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be null or blank");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name cannot be null or blank");
        }

        Objects.requireNonNull(createdBy, "Created by cannot be null");

        allowedAttributes = allowedAttributes != null ? List.copyOf(allowedAttributes) : List.of();
    }

    @Override
    public String getName() {
        return displayName;
    }

    @Override
    public String getCategory() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("%s", displayName);
    }
}
