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
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID(), null);
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID(), null);

        // Act
        List<Category> actual = SearchService.getByName(categoryService, "BALL");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("BALL", actual.getFirst().id());
    }

    @Test
    void getByNameShouldMatchPartOfNameAndIgnoreCase() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", UUID.randomUUID(), null);
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID(), null);

        // Act
        List<Category> actual = SearchService.getByName(categoryService, "instru");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Music Instrument", actual.getFirst().displayName());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID(), null);

        // Act
        List<Category> actual = SearchService.getByName(categoryService, "xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNameIsNullOrBlank() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", UUID.randomUUID(), null);

        // Act & Assert
        assertTrue(SearchService.getByName(categoryService, null).isEmpty());
        assertTrue(SearchService.getByName(categoryService, "").isEmpty());
        assertTrue(SearchService.getByName(categoryService, " ").isEmpty());
    }

    @Test
    void shouldGetCategoryByCategory() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID(), null);
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID(), null);

        // Act
        List<Category> actual = SearchService.getByName(categoryService, "VEHICLE");

        // Assert
        // Should be one when repository is empty and no categories is created in constructor of InMemoryCategoryRepository
        assertEquals(2, actual.size());
        assertEquals("Vehicle", actual.getFirst().displayName());
    }

    @Test
    void getByCategoryShouldMatchPartOfIdAndIgnoreCase() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", UUID.randomUUID(), null);
        categoryService.createCategory("VEHICLE", "Vehicle", UUID.randomUUID(), null);

        // Act
        List<Category> actual = SearchService.getByName(categoryService, "music");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("MUSIC_INSTRUMENTS", actual.getFirst().id());
    }

    @Test
    void getByCategoryShouldReturnEmptyListWhenCategoryIsNullOrBlank() {
        // Arrange
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        categoryService.createCategory("BALL", "Ball", UUID.randomUUID(), null);

        // Act & Assert
        assertTrue(SearchService.getByName(categoryService, null).isEmpty());
        assertTrue(SearchService.getByName(categoryService, "").isEmpty());
        assertTrue(SearchService.getByName(categoryService, " ").isEmpty());
    }
}
