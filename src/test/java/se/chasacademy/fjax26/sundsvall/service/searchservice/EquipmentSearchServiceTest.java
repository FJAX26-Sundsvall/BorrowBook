package se.chasacademy.fjax26.sundsvall.service.searchservice;

import net.bytebuddy.matcher.FilterableList;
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
        equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);

        // Act
        String actual = SearchService.getByName(equipmentService, "Fotball").getFirst().getName();

        // Assert
        assertEquals("Fotball", actual);
    }

    @Test
    void getByNameShouldMatchPartOfName() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        
        equipmentService.createEquipment("Fotboll", "Round", "SPORT", null, null, null);
        equipmentService.createEquipment("Volvo", "Bil", "VEHICLE_CAR", null, null, null);

        // Act
        List<Equipment> actual = SearchService.getByName(equipmentService, "fot");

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
        
        equipmentService.createEquipment("Fotboll", "Round", "SPORT", null, null, null);

        // Act
        List<Equipment> actual = SearchService.getByName(equipmentService, "FOTBOLL");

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
        

        // Act
        List<Equipment> actual = SearchService.getByName(equipmentService, "Fotball");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        
        equipmentService.createEquipment("Fotboll", "Round", "SPORT", null, null, null);

        // Act
        List<Equipment> actual = SearchService.getByName(equipmentService, "xyz");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getEquipmentByNameShouldReturnAllEquipmentWithSameName() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        
        equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);
        equipmentService.createEquipment("Fotball", "Rounder", "SPORT", null, null, null);

        // Act
        List<Equipment> actual = SearchService.getByName(equipmentService, "Fotball");

        // Assert
        assertEquals(2, actual.size());
    }

    @Test
    void getByNameShouldReturnEmptyListWhenNameIsNullOrBlank() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        
        equipmentService.createEquipment("Soccer Ball", "Round", "SPORT", null, null, null);

        // Act & Assert
        assertTrue(SearchService.getByName(equipmentService, null).isEmpty());
        assertTrue(SearchService.getByName(equipmentService, "").isEmpty());
        assertTrue(SearchService.getByName(equipmentService, " ").isEmpty());
    }

    @Test
    void shouldGetEquipmentByCategory() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);
        equipmentService.createEquipment("Volvo", "Bil", "VEHICLE_CAR", null, null, null);

        // Act
        List<Equipment> actual = SearchService.getByCategory(equipmentService, "VEHICLE");

        // Assert
        assertEquals(1, actual.size());
        assertEquals("Volvo", actual.getFirst().getName());
        assertEquals("VEHICLE_CAR", actual.getFirst().getCategory());
    }

    @Test
    void getByCategoryShouldMatchPartOfCategoryAndIgnoreCase() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        
        equipmentService.createEquipment("Gibson Gitarr", "Plinkplonk", "MUSIC_INSTRUMENTS", null, null, null);
        equipmentService.createEquipment("Volvo", "Bil", "VEHICLE_CAR", null, null, null);

        // Act
        List<Equipment> actual = SearchService.getByCategory(equipmentService, "music");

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
        
        equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);

        // Act & Assert
        assertTrue(SearchService.getByCategory(equipmentService, null).isEmpty());
        assertTrue(SearchService.getByCategory(equipmentService, "").isEmpty());
        assertTrue(SearchService.getByCategory(equipmentService, " ").isEmpty());
    }
}
