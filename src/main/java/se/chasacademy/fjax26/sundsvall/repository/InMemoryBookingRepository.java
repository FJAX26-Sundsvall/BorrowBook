package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;

import java.util.*;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, Booking> bookings = new HashMap<>();


    ///// Map.put() returns null for a new entry and the previous value when updating.
    /// // We return the saved booking so BookingService always receives the correct object.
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
