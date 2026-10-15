package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class CategoryServiceTest {
    @Test
    public void shouldReturnImmutableSet() {
        // Arrange
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);

        // Act
        Set<String> immutableMap = categoryService.getCategories();
    
        // Assert
        assertThrows(UnsupportedOperationException.class, () -> immutableMap.remove("name"));
    
    }
      
}
