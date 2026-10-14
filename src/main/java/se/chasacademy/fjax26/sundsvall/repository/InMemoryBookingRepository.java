package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, Booking> bookings = new HashMap<>();

    @Override
    public void saveBooking(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    @Override
    public Booking getBookingById(UUID id) {
        return bookings.get(id);
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookings.values().stream().toList();
    }

}
