package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.List;
import java.util.UUID;

public interface BookingRepository {
    void saveBooking(Booking booking);
    Booking getBookingById(UUID id);
    List<Booking> getAllBookings();

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }
}
