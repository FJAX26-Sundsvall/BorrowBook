package se.chasacademy.fjax26.sundsvall.service.searchservice;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CategorySearchServiceTest {

    @Test
    void shouldGetCategoryByName() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        SearchService<Category> searchService = new CategorySearchService(categoryService);
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID());
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID());

        // Act
        List<Category> actual = searchService.getByName("Ball");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("BALL", actual.getFirst().idName());
    }

    @Test
    void getByNameShouldMatchPartOfNameAndIgnoreCase() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        SearchService<Category> searchService = new CategorySearchService(categoryService);
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", UUID.randomUUID());
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID());

        // Act
        List<Category> actual = searchService.getByName("instru");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Music Instrument", actual.getFirst().displayName());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        SearchService<Category> searchService = new CategorySearchService(categoryService);
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID());

        // Act
        List<Category> actual = searchService.getByName("xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNameIsNullOrBlank() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        SearchService<Category> searchService = new CategorySearchService(categoryService);
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", UUID.randomUUID());

        // Act & Assert
        assertTrue(searchService.getByName(null).isEmpty());
        assertTrue(searchService.getByName("").isEmpty());
        assertTrue(searchService.getByName(" ").isEmpty());
    }

    @Test
    void shouldGetCategoryByCategory() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        SearchService<Category> searchService = new CategorySearchService(categoryService);
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID());
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID());

        // Act
        List<Category> actual = searchService.getByCategory("VEHICLE");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Vehicle", actual.getFirst().displayName());
    }

    @Test
    void getByCategoryShouldMatchPartOfIdAndIgnoreCase() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        SearchService<Category> searchService = new CategorySearchService(categoryService);
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", UUID.randomUUID());
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID());

        // Act
        List<Category> actual = searchService.getByCategory("music");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("MUSIC_INSTRUMENTS", actual.getFirst().idName());
    }

    @Test
    void getByCategoryShouldReturnEmptyListWhenCategoryIsNullOrBlank() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        SearchService<Category> searchService = new CategorySearchService(categoryService);
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID());

        // Act & Assert
        assertTrue(searchService.getByCategory(null).isEmpty());
        assertTrue(searchService.getByCategory("").isEmpty());
        assertTrue(searchService.getByCategory(" ").isEmpty());
    }
}
