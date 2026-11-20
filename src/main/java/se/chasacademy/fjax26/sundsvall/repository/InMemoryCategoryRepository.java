package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.util.CategorySeeder;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<String, Category> categories;
    private final ReentrantLock lock = new ReentrantLock();


    public InMemoryCategoryRepository() {
        this.categories = new HashMap<>();

        CategorySeeder.seedInitialCategories().forEach(this::save);
    }

    @Override
    public Category save(Category category) {
        lock.lock();
        try {
            categories.put(category.id(), category);
            return category;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<Category> findById(String id) {
        lock.lock();
        try {
            return Optional.ofNullable(categories.get(id));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Category> findAll(){
        lock.lock();
        try {
            return List.copyOf(categories.values());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean existsById(String id) {
        lock.lock();
        try {
            return categories.containsKey(id);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean deleteById(String id) {
        lock.lock();
        try {
            return (categories.remove(id) != null);
        } finally {
            lock.unlock();
        }
    }

}
