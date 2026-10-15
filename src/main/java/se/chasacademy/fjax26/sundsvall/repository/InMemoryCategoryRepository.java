package se.chasacademy.fjax26.sundsvall.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final List<String> categories;

    public InMemoryCategoryRepository() {
        this.categories = new ArrayList<>();
    }

    @Override
    public Set<String> getCategories(){
        return Set.copyOf(categories);
    }

    @Override
    public void saveCategory(String name) {
        categories.add(name);
    }

    @Override
    public void removeCategory(String name) {
        categories.remove(name);
    }
}
