package se.chasacademy.fjax26.sundsvall.repository.postgres;

import org.springframework.jdbc.core.simple.JdbcClient;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PostgresBookingRepository implements BookingRepository {
    private final JdbcClient jdbc;

    public PostgresBookingRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Booking save(Booking booking) {
        return null;
    }

    @Override
    public Optional<Booking> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public List<Booking> findAll() {
        return List.of();
    }

    @Override
    public boolean existsById(UUID id) {
        return false;
    }

    @Override
    public boolean deleteById(UUID id) {
        return false;
    }

    @Override
    public int countActiveBookingsByCustomerId(UUID customerId) {
        return 0;
    }

    @Override
    public List<Booking> findByCustomerId(UUID customerId) {
        return List.of();
    }

    @Override
    public List<Booking> findAllActive() {
        return List.of();
    }

    @Override
    public List<Booking> findActiveByCustomerId(UUID customerId) {
        return List.of();
    }

    @Override
    public Optional<Booking> findActiveById(UUID id) {
        return Optional.empty();
    }
}
