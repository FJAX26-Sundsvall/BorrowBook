package se.chasacademy.fjax26.sundsvall.model;

import java.util.Objects;
import java.util.UUID;

public record Category(
        String id,
        String displayName,
        UUID createdBy
) {
    public Category {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be null or blank");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name cannot be null or blank");
        }
        Objects.requireNonNull(createdBy, "Created by cannot be null");
    }
}
