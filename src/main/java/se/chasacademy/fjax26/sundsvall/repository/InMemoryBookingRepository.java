package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, Booking> bookings = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    /// Map.put() returns null for a new entry and the previous value when updating.
    /// We return the saved booking so BookingService always receives the correct object.
    @Override
    public Booking save(Booking booking) {
        lock.lock();
        try {
            bookings.put(booking.id(), booking);
            return booking;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<Booking> findById(UUID id) {
        lock.lock();
        try {
        return Optional.ofNullable(bookings.get(id));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Booking> findAll() {
        lock.lock();
        try {
            return bookings.values().stream().toList();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean existsById(UUID id) {
        lock.lock();
        try {
            return bookings.containsKey(id);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean deleteById(UUID id) {
        lock.lock();
        try {
            return (bookings.remove(id) != null);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int countActiveBookingsByCustomerId(UUID customerId) {
        return findActiveByCustomerId(customerId).size();
    }

    @Override
    public List<Booking> findByCustomerId(UUID customerId) {
        lock.lock();
        try {
            return bookings.values().stream()
                    .filter(booking -> booking.customerId().equals(customerId))
                    .toList();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Booking> findAllActive(){
        lock.lock();
        try {
            return bookings.values().stream().
                    filter(booking -> booking.status().isActive())
                    .toList();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Booking> findActiveByCustomerId(UUID customerId) {
        lock.lock();
        try {
            return bookings.values().stream()
                    .filter(booking -> booking.customerId().equals(customerId))
                    .filter(booking -> booking.status().isActive())
                    .toList();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<Booking> findActiveById(UUID id) {
        return findById(id)
                .filter(booking -> booking.status().isActive());
    }

}
