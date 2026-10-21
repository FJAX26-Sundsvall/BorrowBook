package se.chasacademy.fjax26.sundsvall.service.searchservice;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentSearchServiceTest {

    @Test
    void shouldGetEquipmentByName() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Fotball", "Round", "BALL");

        // Act
        String actual = searchService.getByName("Fotball").getFirst().getName();

        // Assert
        assertEquals("Fotball", actual);
    }

    @Test
    void getByNameShouldMatchPartOfName() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Fotboll", "Round", "BALL");
        equipmentService.createEquipment("Volvo", "Bil", "VEHICLE");

        // Act
        List<Equipment> actual = searchService.getByName("fot");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Fotboll", actual.getFirst().getName());
    }

    @Test
    void getByNameShouldIgnoreCase() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Fotboll", "Round", "BALL");

        // Act
        List<Equipment> actual = searchService.getByName("FOTBOLL");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Fotboll", actual.getFirst().getName());
    }

    @Test
    void getEquipmentByNameShouldReturnEmptyListWhenNoEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);

        // Act
        List<Equipment> actual = searchService.getByName("Fotball");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Fotboll", "Round", "BALL");

        // Act
        List<Equipment> actual = searchService.getByName("xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getEquipmentByNameShouldReturnAllEquipmentWithSameName() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Fotball", "Round", "BALL");
        equipmentService.createEquipment("Fotball", "Rounder", "BALL");

        // Act
        List<Equipment> actual = searchService.getByName("Fotball");

        // Assert
        assertEquals(2, actual.size());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNameIsNullOrBlank() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Soccer Ball", "Round", "BALL");

        // Act & Assert
        assertTrue(searchService.getByName(null).isEmpty());
        assertTrue(searchService.getByName("").isEmpty());
        assertTrue(searchService.getByName(" ").isEmpty());
    }

    @Test
    void shouldGetEquipmentByCategory() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Fotball", "Round", "BALL");
        equipmentService.createEquipment("Volvo", "Bil", "VEHICLE");

        // Act
        List<Equipment> actual = searchService.getByCategory("VEHICLE");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Volvo", actual.getFirst().getName());
        assertEquals("VEHICLE", actual.getFirst().getCategoryId());
    }

    @Test
    void getByCategoryShouldMatchPartOfCategoryAndIgnoreCase() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Gibson Gitarr", "Plinkplonk", "MUSIC_INSTRUMENTS");
        equipmentService.createEquipment("Volvo", "Bil", "VEHICLE");

        // Act
        List<Equipment> actual = searchService.getByCategory("music");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Gibson Gitarr", actual.getFirst().getName());
    }

    @Test
    void getByCategoryShouldReturnEmptyListWhenCategoryIsNullOrBlank() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        SearchService<Equipment> searchService = new EquipmentSearchService(equipmentService);
        equipmentService.createEquipment("Fotball", "Round", "BALL");

        // Act & Assert
        assertTrue(searchService.getByCategory(null).isEmpty());
        assertTrue(searchService.getByCategory("").isEmpty());
        assertTrue(searchService.getByCategory(" ").isEmpty());
    }
}
