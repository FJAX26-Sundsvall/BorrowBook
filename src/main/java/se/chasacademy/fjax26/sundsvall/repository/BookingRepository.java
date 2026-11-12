package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository {
    Booking save(Booking booking);
    Optional<Booking> findById(UUID id);
    List<Booking> findAll();
    boolean existsById(UUID id);
    boolean deleteById(UUID id);
    int countActiveBookingsByCustomerId(UUID customerId);
    List<Booking> findByCustomerId(UUID customerId);
    List<Booking> findAllActive();
    List<Booking> findActiveByCustomerId(UUID customerId);
    default UUID generateRandomId() {
        return UUID.randomUUID();
    }
    Optional<Booking> findActiveById(UUID id);
}
