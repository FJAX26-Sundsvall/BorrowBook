package se.chasacademy.fjax26.sundsvall.repository.postgres;

import org.springframework.jdbc.core.simple.JdbcClient;
import se.chasacademy.fjax26.sundsvall.model.Activity;
import se.chasacademy.fjax26.sundsvall.repository.ActivityRepository;

import java.util.List;
import java.util.Optional;

public class PostgresActivityRepository implements ActivityRepository {
    private final JdbcClient jdbc;

    public PostgresActivityRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Activity save(Activity activity) {
        return null;
    }

    @Override
    public List<Activity> findAll() {
        return List.of();
    }

    @Override
    public Optional<Activity> findById(Long id) {
        return Optional.empty();
    }
}
