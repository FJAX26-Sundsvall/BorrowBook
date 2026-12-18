package se.chasacademy.fjax26.sundsvall.repository.postgres;

import org.springframework.jdbc.core.simple.JdbcClient;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;

public class PostgresCategoryRepository implements CategoryRepository {
    private final JdbcClient jdbc;

    public PostgresCategoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Category save(Category category) {
        return null;
    }

    @Override
    public Optional<Category> findById(String categoryId) {
        return Optional.empty();
    }

    @Override
    public List<Category> findAll() {
        return List.of();
    }

    @Override
    public boolean existsById(String categoryId) {
        return false;
    }

    @Override
    public boolean deleteById(String categoryId) {
        return false;
    }
}
