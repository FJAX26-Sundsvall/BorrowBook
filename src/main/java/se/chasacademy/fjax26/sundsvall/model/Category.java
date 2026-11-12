package se.chasacademy.fjax26.sundsvall.model;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/// Immutable grouping of equipment that also defines which attributes equipment in the group may carry.
///
/// @param id                Unique, upper-case style ID used as the key everywhere (e.g. `"SPORT"`).
/// @param displayName       Human-readable name shown to users.
/// @param createdBy         ID of the user who created the category.
/// @param allowedAttributes Attribute definitions permitted on equipment in this category; never null.
public record Category (
        String id,
        String displayName,
        UUID createdBy,
        List<AttributeDefinition> allowedAttributes
) {

    /// Validates the components and replaces `allowedAttributes` with an immutable copy (empty list if null).
    ///
    /// @throws IllegalArgumentException if id or displayName is null or blank.
    /// @throws NullPointerException     if createdBy is null.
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

    /// Alias for [#displayName()], kept for callers that expect a getter-style name.
    ///
    /// @return The display name.
    public String getName() {
        return displayName;
    }

    /// Alias for [#id()], kept for callers that expect a getter-style name.
    ///
    /// @return The category ID.
    public String getCategory() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("%s", displayName);
    }
}
