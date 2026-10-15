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
        categories.put(category.idName(), category);
    }

    @Override
    public Optional<Category> findById(String idName) {
        return Optional.ofNullable(categories.get(idName));
    }

    @Override
    public List<Category> getCategories(){
        return List.copyOf(categories.values());
    }

    @Override
    public boolean existsById(String idName) {
        return categories.containsKey(idName);
    }

    @Override
    public boolean removeCategory(String idName) {
        return (categories.remove(idName) != null);
    }
}
