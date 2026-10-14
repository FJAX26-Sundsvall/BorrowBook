package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class CategoryServiceTest {
    @Test
    public void shouldReturnImmutableMap() {
        // Arrange
        CategoryService categoryService = new CategoryService();

        // Act
        Map<String, String> immutableMap = categoryService.getCategories();
    
        // Assert
        assertThrows(UnsupportedOperationException.class, () -> immutableMap.put("key", "value"));
    
    }
      
}
