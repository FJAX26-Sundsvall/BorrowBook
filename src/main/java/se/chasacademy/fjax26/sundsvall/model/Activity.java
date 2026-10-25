package se.chasacademy.fjax26.sundsvall.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record Activity(
        UUID id,
        String type,
        String description,
        LocalDateTime timestamp
) {
}
