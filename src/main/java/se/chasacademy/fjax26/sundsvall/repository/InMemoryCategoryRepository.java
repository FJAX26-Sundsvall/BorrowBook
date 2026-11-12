package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;

import java.util.*;

/// [CategoryRepository] backed by an in-memory `HashMap` keyed by category ID. Not thread-safe.
///
/// A fixed set of demo categories is seeded in the constructor, see [#seedInitialCategories()].
public class InMemoryCategoryRepository implements CategoryRepository {
    private final Map<String, Category> categories;

    /// Creates an empty repository and immediately seeds it with the initial demo categories.
    public InMemoryCategoryRepository() {
        this.categories = new HashMap<>();

        seedInitialCategories();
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


    /// This is a temporary method; save of initial categories. It has more to do with showing how they are structured and made.
    /// Size in SHOES take in Integer, while Size in SPORT takes String, this is because size in sport can be XL, 1, 5, 40, etc.
    /// String for flexibility there.
    private void seedInitialCategories() {
        UUID user = UUID.randomUUID();

        Category tableCategory = new Category("TABLE", "Table", user, List.of(
                new AttributeDefinition("length_cm", "Length(cm)", Integer.class, true),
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

        Category sportCategory = new Category("SPORT", "Sport & Fritid", user, List.of(
                new AttributeDefinition("size", "Size", String.class, false),
                new AttributeDefinition("length_cm", "Length(cm)", Integer.class, false),
                new AttributeDefinition("weight_kg", "Weight(kg)", Double.class, false),
                new AttributeDefinition("target_group", "Target Group", String.class, false)

        ));

        Category musicCategory = new Category("MUSIC_INSTRUMENTS", "Music Instruments", user, List.of(
                new AttributeDefinition("size", "Size", String.class, false),
                new AttributeDefinition("type", "Type", String.class, false)
        ));

        Category vehicleCategory = new Category("VEHICLE_CAR", "Vehicle", user, List.of(
                new AttributeDefinition("color", "Color", String.class, false),
                new AttributeDefinition("doors", "Doors", Integer.class, false)
        ));

        saveCategory(tableCategory);
        saveCategory(shoeCategory);
        saveCategory(filmCategory);
        saveCategory(sportCategory);
        saveCategory(musicCategory);
        saveCategory(vehicleCategory);
    }
}
