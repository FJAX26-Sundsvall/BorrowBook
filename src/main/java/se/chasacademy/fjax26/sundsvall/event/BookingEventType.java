package se.chasacademy.fjax26.sundsvall.event;

/// Kind of [BookingEvent]. `CREATED`, `RETURNED` and `CANCELLED` mirror the booking lifecycle;
/// `OVERDUE` is emitted by `BookingService.checkOverdueBookings()` the first time a booking is seen past its due date.
public enum BookingEventType {
    CREATED,
    RETURNED,
    CANCELLED,
    OVERDUE
}
