package se.chasacademy.fjax26.sundsvall.repository.json;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JsonBookingRepository extends AbstractJsonRepository<Booking, UUID> implements BookingRepository {

    public JsonBookingRepository(Path path) {
        super(path, Booking.class, Booking::id);
    }

    @Override
    public int countActiveBookingsByCustomerId(UUID customerId) {
        return (int) data.values().stream()
                .filter(b -> b.status().isActive())
                .filter(b -> b.customerId().equals(customerId))
                .count();
    }

    @Override
    public List<Booking> findByCustomerId(UUID customerId) {
        return data.values().stream()
                .filter(b -> b.customerId().equals(customerId))
                .toList();
    }

    @Override
    public List<Booking> findAllActive() {
        return data.values().stream()
                .filter(b -> b.status().isActive())
                .toList();
    }

    @Override
    public List<Booking> findActiveByCustomerId(UUID customerId) {
        return data.values().stream()
                .filter(b -> b.status().isActive())
                .filter(b -> b.customerId().equals(customerId))
                .toList();
    }

    @Override
    public Optional<Booking> findActiveById(UUID id) {
        return findById(id)
                .filter(b -> b.status().isActive());
    }
}
