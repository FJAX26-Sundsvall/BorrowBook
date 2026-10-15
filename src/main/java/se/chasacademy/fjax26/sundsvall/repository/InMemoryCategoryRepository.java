package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.*;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<String, Category> categories;

    public InMemoryCategoryRepository() {
        this.categories = new HashMap<>();
    }

    @Override
    public void saveCategory(Category category) {
        categories.put(category.id(), category);
    }

    @Override
    public Optional<Category> findById(String id) {
        return Optional.ofNullable(categories.get(id));
    }

    @Override
    public List<Category> getCategories(){
        return List.copyOf(categories.values());
    }

    @Override
    public boolean existsById(String id) {
        return categories.containsKey(id);
    }

    @Override
    public boolean removeCategory(String id) {
        return (categories.remove(id) != null);
    }
}
