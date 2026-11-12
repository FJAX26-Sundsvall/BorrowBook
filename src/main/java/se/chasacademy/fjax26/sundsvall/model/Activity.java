package se.chasacademy.fjax26.sundsvall.model;

import java.time.LocalDateTime;

/// Immutable audit log entry describing a single booking event.
///
/// @param id          Sequential ID assigned by the service that logged the activity.
/// @param type        Kind of event.
/// @param description Free-text details, e.g. the affected booking ID.
/// @param timestamp   When the event was logged.
public record Activity(
        long id,
        ActivityType type,
        String description,
        LocalDateTime timestamp
) {}