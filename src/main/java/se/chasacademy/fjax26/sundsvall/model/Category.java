package se.chasacademy.fjax26.sundsvall.model;

import java.util.Objects;
import java.util.UUID;

public record Category(
        String idName,
        String displayName,
        UUID createdBy
) {
    public Category {
        if (idName == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name cannot be null or blank");
        }

        Objects.requireNonNull(createdBy, "Created by cannot be null");
    }

    @Override
    public String toString() {
        return String.format("%s", displayName);
    }
}
