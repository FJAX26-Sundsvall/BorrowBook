package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;

import java.util.*;

/// [BookingRepository] backed by an in-memory `HashMap` keyed by booking ID. Not thread-safe; data is lost when the JVM exits.
public class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, Booking> bookings = new HashMap<>();


    /// Stores the booking, replacing any previous version with the same ID.
    ///
    /// `Map.put()` returns `null` for a new entry and the previous value when updating,
    /// so the saved booking itself is returned to make sure [se.chasacademy.fjax26.sundsvall.service.BookingService]
    /// always receives the correct object.
    @Override
    public Booking save(Booking booking) {
        bookings.put(booking.id(), booking);
        return booking;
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

    @Override
    public int countActiveBookingsByCustomerId(UUID customerId) {
        return findActiveByCustomerId(customerId).size();
    }

    @Override
    public List<Booking> findByCustomerId(UUID customerId) {
        return bookings.values().stream()
                .filter(booking -> booking.customerId().equals(customerId))
                .toList();
    }

    @Override
    public List<Booking> findAllActive(){
        return bookings.values().stream().
                filter(booking -> booking.status().isActive())
                .toList();
    }

    @Override
    public List<Booking> findActiveByCustomerId(UUID customerId) {
        return bookings.values().stream()
                .filter(booking -> booking.customerId().equals(customerId))
                .filter(booking -> booking.status().isActive())
                .toList();
    }

    @Override
    public Optional<Booking> findActiveById(UUID id) {
        return findById(id)
                .filter(booking -> booking.status().isActive());
    }

}
