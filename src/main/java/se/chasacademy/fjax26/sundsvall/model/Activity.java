package se.chasacademy.fjax26.sundsvall.model;

import java.time.LocalDateTime;

public record Activity(
        long id,
        ActivityType type,
        String description,
        LocalDateTime timestamp
) {
}