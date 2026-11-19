package se.chasacademy.fjax26.sundsvall.model;

public enum ActivityType {
    USER_CREATED("User created"),
    USER_STATUS_CHANGED("User status changed"),

    EQUIPMENT_CREATED("Equipment created"),
    EQUIPMENT_STATUS_CHANGED("Equipment status changed"),

    CATEGORY_CREATED("Category created"),
    CATEGORY_REMOVED("Category removed"),

    BOOKING_CREATED("Booking created"),
    BOOKING_CANCELED("Booking canceled"),
    BOOKING_RETURNED("Booking returned"),

    UNAUTHORIZED_ACCESS("Unauthorized access");

    private final String formatted;

    ActivityType(String formatted) {
        this.formatted = formatted;
    }

    public String format() {
        return formatted;
    }
}