package se.chasacademy.fjax26.sundsvall.repository.json;

import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;
import se.chasacademy.fjax26.sundsvall.util.CategorySeeder;

import java.nio.file.Path;

public class JsonCategoryRepository extends AbstractJsonRepository<Category, String> implements CategoryRepository {

    public JsonCategoryRepository(Path filePath) {
        super(filePath, Category.class, Category::id);

        CategorySeeder.seedInitialCategories().forEach(this::save);
    }

}
