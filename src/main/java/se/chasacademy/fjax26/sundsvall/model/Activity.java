package se.chasacademy.fjax26.sundsvall.model;


import java.time.LocalDateTime;
import java.util.UUID;

public record Activity(
        long id,
        UUID userId,
        ActivityType type,
        String description,
        LocalDateTime timestamp
) {}