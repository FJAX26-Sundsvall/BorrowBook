package se.chasacademy.fjax26.sundsvall.model;

public record AttributeDefinition(
        String name,
        String displayName,
        Class<?> type,
        boolean required
) {}
