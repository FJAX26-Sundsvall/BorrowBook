package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<String, Category> categories = new HashMap<>();

    @Override
    public void save(Category category) {
        categories.put(category.id(), category);
    }

    @Override
    public Optional<Category> findById(String id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> findAll() {
        return List.copyOf(categories.values());
    }

    @Override
    public boolean existsById(String id) {
        return categories.containsKey(id);
    }

    @Override
    public boolean deleteById(String id) {
        return (categories.remove(id) != null);
    }


}
