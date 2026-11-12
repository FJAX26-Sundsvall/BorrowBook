package se.chasacademy.fjax26.sundsvall.model;

/// Describes one attribute that equipment in a [Category] may (or must) carry,
/// e.g. `size` as an `Integer` for shoes. Used to validate the attribute map of new equipment.
///
/// @param name        Key used in the equipment's attribute map (e.g. `"length_cm"`).
/// @param displayName Human-readable label (e.g. `"Length(cm)"`).
/// @param type        Expected Java type of the value; checked with `isInstance`.
/// @param required    Whether the attribute must be present when creating equipment.
public record AttributeDefinition(
        String name,
        String displayName,
        Class<?> type,
        boolean required
) {}
