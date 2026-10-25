package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CategoryServiceTest {
    @Test
    public void shouldReturnImmutableSet() {
        // Arrange
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);

        // Act
        List<Category> immutableMap = categoryService.getAll();
    
        // Assert
        assertThrows(UnsupportedOperationException.class, immutableMap::removeFirst);
    
    }

    @Test
    public void shouldCreateCategory() {
        // Arrange
        UserRepository userRepository = new InMemoryUserRepository();

        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);

        String idName = "SKOR";
        String displayName = "Skor";

        // Act
        categoryService.createCategory(idName, displayName, userRepository.generateRandomId(), null);
        List<Category> categories = categoryService.getAll();

        // Assert
        assertEquals(idName, categoryService.getCategoryById(idName).id());
        assertEquals(displayName, categoryService.getCategoryById(idName).displayName());

    }

}
