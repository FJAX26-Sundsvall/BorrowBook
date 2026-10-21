package se.chasacademy.fjax26.sundsvall.repository;

import org.w3c.dom.Attr;
import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.*;

public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<String, Category> categories;

    public InMemoryCategoryRepository() {
        this.categories = new HashMap<>();

        seedInitialCategories();
    }

    @Override
    public void saveCategory(Category category) {
        categories.put(category.id(), category);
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

    private void seedInitialCategories() {
        UUID user = UUID.randomUUID();

        Category tableCategory = new Category("TABLE", "Table", user, List.of(
                new AttributeDefinition("length_cm", "Length", Integer.class, true),
                new AttributeDefinition("width_cm", "Width", Integer.class, true),
                new AttributeDefinition("height_cm", "Height", Integer.class, true)
            ));

        Category shoeCategory = new Category("SHOES", "Shoes", user, List.of(
                new AttributeDefinition("size", "Size", Integer.class, true),
                new AttributeDefinition("color", "Color", String.class, false)
        ));

        Category filmCategory = new Category("FILM", "Film", user, List.of(
                new AttributeDefinition("format", "Format", String.class, false),
                new AttributeDefinition("duration_minutes", "Duration(min)", Integer.class, true),
                new AttributeDefinition("age_rating", "Age Rating", Integer.class, true)
        ));

        Category sportCategory = new Category("SPORT", "Sport", user, List.of(
                new AttributeDefinition()
        ));

        saveCategory(tableCategory);
        saveCategory(shoeCategory);
        saveCategory(filmCategory);
    }
}
