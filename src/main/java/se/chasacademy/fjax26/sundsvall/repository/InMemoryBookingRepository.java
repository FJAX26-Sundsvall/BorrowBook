package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.*;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, Booking> bookings = new HashMap<>();

    @Override
    public Booking save(Booking booking) {
        return bookings.put(booking.id(), booking);
    }

    @Override
    public Optional<Booking> findById(UUID id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return bookings.values().stream().toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return bookings.containsKey(id);
    }

    @Override
    public boolean deleteById(UUID id) {
        return (bookings.remove(id) != null);
    }
}
