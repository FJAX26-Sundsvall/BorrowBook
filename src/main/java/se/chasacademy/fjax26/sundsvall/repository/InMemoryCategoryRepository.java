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
    public Set<String> getCategories()
            throws
            NullPointerException {

        return Set.copyOf(categories);
    }

    @Override
    public void addCategory(String name)
            throws
            IllegalArgumentException,
            UnsupportedOperationException,
            NullPointerException,
            ClassCastException {

        categories.add(name);
    }

    @Override
    public void deleteCategory(String name)
            throws
            IllegalArgumentException,
            UnsupportedOperationException {

        categories.remove(name);
    }

    @Override
    public void removeCategory(String trummor) {
        categories.remove(trummor);
    }
}
