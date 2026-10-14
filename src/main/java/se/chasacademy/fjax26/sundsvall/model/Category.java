package se.chasacademy.fjax26.sundsvall.model;

import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Category {
    // ex: "VEHICLE", "Fordon"
    private final Map<String, String> categories = new HashMap<>();

    public void addCategory(String key, String name) {
        categories.put(key, name);
    }

    public void removeCategoryByKey(String key) {
        categories.remove(key);
    }

    public Map<String, String> getCategories() {
        return Map.copyOf(categories);
    }

    public String getCategoryByKey(String key) {
        return categories.get(key);
    }
}
