package se.chasacademy.fjax26.sundsvall.model;

/// Kinds of events recorded in the activity log. One value per booking lifecycle transition.
public enum ActivityType {
    BOOKING_CREATED,
    BOOKING_CANCELED,
    BOOKING_RETURNED
}