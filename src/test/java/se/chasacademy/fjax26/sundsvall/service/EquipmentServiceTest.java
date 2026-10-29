package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentSearchFields;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;
import se.chasacademy.fjax26.sundsvall.model.SearchQuery;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class EquipmentServiceTest {

    @Test
    void shouldCreateEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act
        Equipment actual = equipmentService.createEquipment("Fotboll", "Round", "SPORT", null, null, null);

        // Assert
        assertNotNull(actual.getId());
        assertEquals("Fotboll", actual.getName());
        assertEquals("SPORT", actual.getCategory());
        assertEquals(actual, repository.getEquipmentById(actual.getId()));
    }

    @Test
    void createEquipmentShouldThrowExceptionWhenCategoryIsNull() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> equipmentService.createEquipment("Fotboll", "Round", null, null, null, null));
    }

    @Test
    void createdEquipmentShouldHaveDifferentIds() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act
        Equipment equipment1 = equipmentService.createEquipment("Fotboll", "Round", "SPORT", null, null, null);
        Equipment equipment2 = equipmentService.createEquipment("Basketball", "Round", "SPORT", null, null, null);

        // Assert
        assertNotEquals(equipment1.getId(), equipment2.getId());
    }

    @Test
    void shouldGetById() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        Equipment expected = equipmentService.createEquipment("Fotboll", "Round", "SPORT", null, null, null);

        // Act
        Equipment actual = equipmentService.getById(expected.getId());

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void shouldRemoveEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        Equipment expectedRemoved = equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);
        Equipment expectedRemaining = equipmentService.createEquipment("Volvo", "Bil", "VEHICLE_CAR", null, null, null);

        // Act
        equipmentService.removeEquipment(expectedRemoved.getId());

        // Assert
        assertNull(equipmentService.getById(expectedRemoved.getId()));
        assertNotNull(equipmentService.getById(expectedRemaining.getId()));
    }

    @Test
    void shouldGetEquipmentByName() {
         // Arrange
         InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
         CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
         EquipmentService equipmentService = new EquipmentService(repository, categoryService);
         equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);

         // Act
        String actual = equipmentService.getByName("Fotball").getFirst().getName();

         // Assert
         assertEquals("Fotball", actual);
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
        List<Equipment> actual = equipmentService.getByCategory("VEHICLE_CAR");

        // Assert

        assertEquals(1, actual.size());
        assertEquals("Volvo", actual.getFirst().getName());
        assertEquals("VEHICLE_CAR", equipmentService.getByCategory("VEHICLE_CAR").getFirst().getCategory());
    }

    @Test
    void shouldGetAllEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);
        equipmentService.createEquipment("Basketball", "Round", "SPORT", null, null, null);

        // Act
        List<Equipment> actual = equipmentService.getAll();

        // Assert
        assertEquals(2, actual.size());
    }

    @Test
    void getAllShouldReturnEmptyListWhenNoEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);

        // Act
        List<Equipment> actual = equipmentService.getAll();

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
         List<Equipment> actual = equipmentService.getByName("Fotball");

         // Assert
         assertEquals(2, actual.size());
     }

    @Test
    void shouldCreateEquipmentWithValidAttributeDefinitions() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, true),
                new AttributeDefinition("transmission", "Transmission", String.class, true)
        );
        Category motoCategory = categoryService.createCategory("MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act
        Equipment equipment = equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "Yamaha Center",
                Map.of("engine_cc", 599, "transmission", "6-speed manual"));

        // Assert
        assertEquals("engine_cc", motoCategory.allowedAttributes().getFirst().name());
        assertEquals(599, equipment.getAttributes().get("engine_cc"));
        assertEquals("6-speed manual", equipment.getAttributes().get("transmission"));
    }

    @Test
    void createEquipmentWithMissingRequiredAttributeShouldThrow() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, true),
                new AttributeDefinition("transmission", "Transmission", String.class, true)
        );
        categoryService.createCategory("MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act & Assert: Missing Required attribute: `transmission` is required(true) in definition
        assertThrows(IllegalArgumentException.class, () ->
                equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "Yamaha Center",
                Map.of("engine_cc", 599
                )));
    }

    @Test
    void shouldCreateEquipmentWithoutNonRequiredAttribute() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory("MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act & Assert: No attributes required, both false.
        assertDoesNotThrow(() -> equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "Yamaha Center",
                Map.of()
        ));
        assertDoesNotThrow(() -> equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "Yamaha Center",
                null
        ));
    }

    @Test
    void shouldCreateEquipmentWithEmptyOrNullManufacturerAndSupplier() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory("MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act
        Equipment yamaha = equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of()
        );
        Equipment bmw = equipmentService.createEquipment(
                "BMW S1000RR", "BMW bajk", "MOTO",
                "", null,
                Map.of()
        );

        // Assert
        assertEquals("Yamaha", yamaha.getManufacturer());
        assertEquals("Unknown", yamaha.getSupplier());
        assertEquals("Unknown", bmw.getManufacturer());
        assertEquals("Unknown", bmw.getSupplier());
    }

    @Test
    void markAsBookedShouldChangeEquipmentStatusToBooked() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory("MOTO", "Motorcycle", UUID.randomUUID(), defs);
        Equipment yamaha = equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of()
        );
        assertEquals(EquipmentStatus.AVAILABLE, yamaha.getStatus());

        // Act
        equipmentService.markAsBooked(yamaha.getId());

        // Assert
        assertEquals(EquipmentStatus.BOOKED, yamaha.getStatus());
    }

    @Test
    void markAsBookedWhenUnderMaintenanceShouldThrow() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory("MOTO", "Motorcycle", UUID.randomUUID(), defs);
        Equipment yamaha = equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of()
        );
        equipmentService.markUnderMaintenance(yamaha.getId());
        assertEquals(EquipmentStatus.MAINTENANCE, yamaha.getStatus());

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsBooked(yamaha.getId())
                );
    }

    @Test
    void retiredEquipmentShouldBeUnableToHaveStatusChanged() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory("MOTO", "Motorcycle", UUID.randomUUID(), defs);
        Equipment yamaha = equipmentService.createEquipment(
                "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of()
        );
        equipmentService.retireEquipment(yamaha.getId());
        assertEquals(EquipmentStatus.RETIRED, yamaha.getStatus());

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markUnderMaintenance(yamaha.getId()));
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsBooked(yamaha.getId()));
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsAvailable(yamaha.getId()));

    }

    @Test
    void shouldReturnEmptyListWhenQueryListIsNull() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));

        // Act
        List<Equipment> searchResult = equipmentService.search(null);

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    void shouldReturnAllWhenQueryListIsEmpty() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));

        // Act
        List<Equipment> searchResult = equipmentService.search(List.of());

        // Assert
        assertEquals(List.of(football, guitar), searchResult);
    }

    @Test
    void shouldFilterOnSingleIncludeQueryIgnoringCase() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "Football goal", "Large", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, footballGoal, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.NAME, "FOOTBALL", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(football, footballGoal), searchResult);
    }

    @Test
    void shouldOnlyReturnItemsMatchingAllIncludeQueries() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment tennisRacket = new Equipment(UUID.randomUUID(), "Tennis racket", "Light", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, tennisRacket, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.CATEGORY, "sport", true),
                new SearchQuery(EquipmentSearchFields.NAME, "tennis", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(tennisRacket), searchResult);
    }

    @Test
    void shouldRemoveItemsMatchingExcludeQuery() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);
        Equipment volvo = new Equipment(UUID.randomUUID(), "Volvo", "Car", "VEHICLE_CAR", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, guitar, volvo));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.CATEGORY, "sport", false));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(guitar, volvo), searchResult);
    }

    @Test
    void shouldCombineIncludeAndExcludeQueries() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment tennisRacket = new Equipment(UUID.randomUUID(), "Tennis racket", "Light", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, tennisRacket, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.CATEGORY, "sport", true),
                new SearchQuery(EquipmentSearchFields.NAME, "football", false));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(tennisRacket), searchResult);
    }

    @Test
    void shouldCombineIncludeAndExcludeQueriesOnSameField() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "Football goal", "Large", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, footballGoal, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.NAME, "foot", true),
                new SearchQuery(EquipmentSearchFields.NAME, "goal", false));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    void shouldRequireAllIncludeQueriesOnSameField() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "Football goal", "Large", "SPORT", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, footballGoal));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.NAME, "foot", true),
                new SearchQuery(EquipmentSearchFields.NAME, "goal", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(footballGoal), searchResult);
    }

    @Test
    void shouldRemoveItemsMatchingAnyExcludeQueryOnSameField() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);
        Equipment volvo = new Equipment(UUID.randomUUID(), "Volvo", "Car", "VEHICLE_CAR", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, guitar, volvo));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.NAME, "foot", false),
                new SearchQuery(EquipmentSearchFields.NAME, "guitar", false));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(volvo), searchResult);
    }

    @Test
    void shouldReturnEmptyListWhenSameTermIsIncludedAndExcluded() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.NAME, "foot", true),
                new SearchQuery(EquipmentSearchFields.NAME, "foot", false));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    void shouldIgnoreQueryWithBlankSearchTerm() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.CATEGORY, "sport", true),
                new SearchQuery(EquipmentSearchFields.NAME, "   ", false));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    void shouldSearchOnDescription() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round leather ball", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.DESCRIPTION, "leather", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    void shouldKeepItemWithoutDescriptionWhenDescriptionIsExcluded() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", null, "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.DESCRIPTION, "acoustic", false));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    void shouldSearchOnStatus() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);
        guitar.setStatus(EquipmentStatus.MAINTENANCE);

        when(repository.getAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.STATUS, "available", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    void shouldSearchOnManufacturer() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment drill = new Equipment(UUID.randomUUID(), "Drill", "Cordless", "TOOLS", "Makita", null, null);
        Equipment saw = new Equipment(UUID.randomUUID(), "Saw", "Hand saw", "TOOLS", "Bahco", null, null);

        when(repository.getAll()).thenReturn(List.of(drill, saw));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.MANUFACTURER, "makita", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(drill), searchResult);
    }

    @Test
    void shouldMatchUnknownWhenManufacturerIsMissing() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment drill = new Equipment(UUID.randomUUID(), "Drill", "Cordless", "TOOLS", "Makita", null, null);
        Equipment hammer = new Equipment(UUID.randomUUID(), "Hammer", "Heavy", "TOOLS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(drill, hammer));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.MANUFACTURER, "unknown", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(hammer), searchResult);
    }

    @Test
    void shouldSearchOnSupplier() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment drill = new Equipment(UUID.randomUUID(), "Drill", "Cordless", "TOOLS", null, "Biltema", null);
        Equipment saw = new Equipment(UUID.randomUUID(), "Saw", "Hand saw", "TOOLS", null, "Ahlsell", null);

        when(repository.getAll()).thenReturn(List.of(drill, saw));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.SUPPLIER, "ahl", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(saw), searchResult);
    }

    @Test
    void shouldSearchOnId() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null);

        when(repository.getAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.ID, guitar.getId().toString(), true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(guitar), searchResult);
    }

    @Test
    void shouldSearchOnAttributeValues() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment skis = new Equipment(UUID.randomUUID(), "Skis", "Classic", "WINTER", null, null, Map.of("length_cm", 180));
        Equipment boots = new Equipment(UUID.randomUUID(), "Boots", "Warm", "WINTER", null, null, Map.of("size", 43));

        when(repository.getAll()).thenReturn(List.of(skis, boots));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class));
        List<SearchQuery> searchQueries = List.of(
                new SearchQuery(EquipmentSearchFields.ATTRIBUTES, "180", true));

        // Act
        List<Equipment> searchResult = equipmentService.search(searchQueries);

        // Assert
        assertEquals(List.of(skis), searchResult);
    }
}