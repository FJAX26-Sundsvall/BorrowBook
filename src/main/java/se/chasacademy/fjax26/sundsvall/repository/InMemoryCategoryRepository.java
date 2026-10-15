package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.*;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<UUID, Category> categories;

    public InMemoryCategoryRepository() {
        this.categories = new HashMap<>();
    }

    @Override
    public void saveCategory(Category category) {
        categories.put(category.id(), category);
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> getCategories(){
        return List.copyOf(categories.values());
    }

    @Override
    public boolean existsById(UUID id) {
        return categories.containsKey(id);
    }

    @Override
    public boolean removeCategory(UUID id) {
        return (categories.remove(id) != null);
    }
}
