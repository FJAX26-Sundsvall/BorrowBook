package se.chasacademy.fjax26.sundsvall.repository.postgres;

import org.springframework.jdbc.core.simple.JdbcClient;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PostgresEquipmentRepository implements EquipmentRepository {
    private final JdbcClient jdbc;

    public PostgresEquipmentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Equipment save(Equipment equipment) {
        return null;
    }

    @Override
    public Optional<Equipment> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public List<Equipment> findAll() {
        return List.of();
    }

    @Override
    public boolean deleteById(UUID id) {
        return false;
    }
}
