package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentNotFoundException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class EquipmentServiceTest {

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);
    LocalDate defaultDate = LocalDate.of(1970, 1, 1);
    
    @Test
    void shouldCreateEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        // Act
        Equipment actual = equipmentService.createEquipment(defaultUser,"Fotboll", "Round", "SPORT", null, null, null, defaultDate, 12);

        // Assert
        assertNotNull(actual.getId());
        assertEquals("Fotboll", actual.getName());
        assertEquals("SPORT", actual.getCategory());
        assertEquals(actual, repository.findById(actual.getId()).orElseThrow());
    }

    @Test
    void createEquipmentShouldThrowExceptionWhenCategoryIsNull() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> equipmentService.createEquipment(defaultUser,"Fotboll", "Round", null, null, null, null, LocalDate.of(1970, 1, 1), 12));
    }

    @Test
    void createdEquipmentShouldHaveDifferentIds() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        // Act
        Equipment equipment1 = equipmentService.createEquipment(defaultUser,"Fotboll", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        Equipment equipment2 = equipmentService.createEquipment(defaultUser,"Basketball", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);

        // Assert
        assertNotEquals(equipment1.getId(), equipment2.getId());
    }

    @Test
    void shouldGetEquipmentById() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        Equipment expected = equipmentService.createEquipment(defaultUser,"Fotboll", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);

        // Act
        Equipment actual = equipmentService.getEquipmentById(expected.getId());

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void shouldRemoveEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService =
                new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService =
                new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        Equipment expectedRemoved = equipmentService.createEquipment(
                defaultUser,"Fotball", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);

        Equipment expectedRemaining = equipmentService.createEquipment(
                defaultUser,"Volvo", "Bil", "VEHICLE_CAR", null, null, null, LocalDate.of(1970, 1, 1), 12);

        // Act
        equipmentService.removeEquipment(defaultUser, expectedRemoved.getId());

        // Assert
        assertThrows(EquipmentNotFoundException.class,
                () -> equipmentService.getEquipmentById(expectedRemoved.getId()));

        assertNotNull(equipmentService.getEquipmentById(expectedRemaining.getId()));
    }

    @Test
    void shouldGetEquipmentByName() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        equipmentService.createEquipment(defaultUser,"Fotball", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);

        // Act
        String actual = equipmentService.getEquipmentByName("Fotball").getFirst().getName();

        // Assert
        assertEquals("Fotball", actual);
    }

    @Test
    void shouldGetEquipmentByCategory() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        equipmentService.createEquipment(defaultUser,"Fotball", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser,"Volvo", "Bil", "VEHICLE_CAR", null, null, null, LocalDate.of(1970, 1, 1), 12);

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByCategory("VEHICLE_CAR");

        // Assert

        assertEquals(1, actual.size());
        assertEquals("Volvo", actual.getFirst().getName());
        assertEquals("VEHICLE_CAR", equipmentService.getEquipmentByCategory("VEHICLE_CAR").getFirst().getCategory());
    }

    @Test
    void shouldGetAllEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        equipmentService.createEquipment(defaultUser,"Fotball", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser,"Basketball", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);

        // Act
        List<Equipment> actual = equipmentService.getAll();

        // Assert
        assertEquals(2, actual.size());
    }

    @Test
    void getAllShouldReturnEmptyListWhenNoEquipment() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> actual = equipmentService.getAll();

        // Assert
        assertTrue(actual.isEmpty());
    }


    @Test
    void getEquipmentByNameShouldReturnAllEquipmentWithSameName() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        equipmentService.createEquipment(defaultUser,"Fotball", "Round", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser,"Fotball", "Rounder", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByName("Fotball");

        // Assert
        assertEquals(2, actual.size());
    }

    @Test
    void shouldCreateEquipmentWithValidAttributeDefinitions() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, true),
                new AttributeDefinition("transmission", "Transmission", String.class, true)
        );
        Category motoCategory = categoryService.createCategory(defaultUser, "MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act
        Equipment equipment = equipmentService.createEquipment(
                defaultUser,"Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "Yamaha Center",
                Map.of("engine_cc", 599, "transmission", "6-speed manual"), LocalDate.of(1970, 1, 1), 12);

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
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, true),
                new AttributeDefinition("transmission", "Transmission", String.class, true)
        );
        categoryService.createCategory(defaultUser, "MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act & Assert: Missing Required attribute: `transmission` is required(true) in definition
        assertThrows(IllegalArgumentException.class, () ->
                equipmentService.createEquipment(
                        defaultUser,"Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                        "Yamaha", "Yamaha Center",
                        Map.of("engine_cc", 599
                        ), LocalDate.of(1970, 1, 1), 12));
    }

    @Test
    void shouldCreateEquipmentWithoutNonRequiredAttribute() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory(defaultUser, "MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act & Assert: No attributes required, both false.
        assertDoesNotThrow(() -> equipmentService.createEquipment(
                defaultUser, "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "Yamaha Center",
                Map.of(),
                LocalDate.of(1970, 1, 1), 12));
        assertDoesNotThrow(() -> equipmentService.createEquipment(
                defaultUser, "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "Yamaha Center",
                null,
                LocalDate.of(1970, 1, 1), 12));
    }

    @Test
    void shouldCreateEquipmentWithEmptyOrNullManufacturerAndSupplier() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory(defaultUser, "MOTO", "Motorcycle", UUID.randomUUID(), defs);

        // Act
        Equipment yamaha = equipmentService.createEquipment(
                defaultUser, "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of(),
                LocalDate.of(1970, 1, 1), 12);
        Equipment bmw = equipmentService.createEquipment(
                defaultUser, "BMW S1000RR", "BMW bajk", "MOTO",
                "", null,
                Map.of(),
                LocalDate.of(1970, 1, 1), 12);

        // Assert
        assertEquals("Yamaha", yamaha.getManufacturer());
        assertEquals(Equipment.UNKNOWN, yamaha.getSupplier());
        assertEquals(Equipment.UNKNOWN, bmw.getManufacturer());
        assertEquals(Equipment.UNKNOWN, bmw.getSupplier());
    }

    @Test
    void markAsBookedShouldChangeEquipmentStatusToBooked() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory(defaultUser, "MOTO", "Motorcycle", UUID.randomUUID(), defs);
        Equipment yamaha = equipmentService.createEquipment(
                defaultUser, "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of(),
                LocalDate.of(1970, 1, 1), 12);
        assertEquals(EquipmentStatus.AVAILABLE, yamaha.getStatus());

        // Act
        Equipment updatedEquipment = equipmentService.markAsBooked(defaultUser, yamaha.getId());

        // Assert
        assertEquals(EquipmentStatus.BOOKED, updatedEquipment.getStatus());
    }

    @Test
    void markAsBookedWhenUnderMaintenanceShouldThrow() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory(defaultUser, "MOTO", "Motorcycle", UUID.randomUUID(), defs);
        Equipment yamaha = equipmentService.createEquipment(
                defaultUser, "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of(),
                LocalDate.of(1970, 1, 1), 12);

        Equipment equipmentMaintenance = equipmentService.markUnderMaintenance(defaultUser, yamaha.getId());
        assertEquals(EquipmentStatus.MAINTENANCE, equipmentMaintenance.getStatus());

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsBooked(defaultUser, yamaha.getId())
        );
    }

    @Test
    void retiredEquipmentShouldBeUnableToHaveStatusChanged() {
        // Arrange
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        List<AttributeDefinition> defs = List.of(
                new AttributeDefinition("engine_cc", "Engine(cc)", Integer.class, false),
                new AttributeDefinition("transmission", "Transmission", String.class, false)
        );
        categoryService.createCategory(defaultUser, "MOTO", "Motorcycle", UUID.randomUUID(), defs);
        Equipment yamaha = equipmentService.createEquipment(
                defaultUser, "Yamaha YZF-R6", "Yamaha motorcycle", "MOTO",
                "Yamaha", "",
                Map.of(),
                LocalDate.of(1970, 1, 1), 12);
        Equipment retiredEquipment = equipmentService.retireEquipment(defaultUser, yamaha.getId());
        assertEquals(EquipmentStatus.RETIRED, retiredEquipment.getStatus());

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markUnderMaintenance(defaultUser, yamaha.getId()));
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsBooked(defaultUser, yamaha.getId()));
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsAvailable(defaultUser, yamaha.getId()));

    }

    @Test
    void searchShouldReturnAllWhenNameAndCategoryAreNull() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters(null, null);

        // Assert
        assertEquals(List.of(football, guitar), searchResult);
    }

    @Test
    void searchShouldReturnAllWhenNameAndCategoryAreBlank() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters("", "   ");

        // Assert
        assertEquals(List.of(football, guitar), searchResult);
    }

    @Test
    void searchShouldFilterOnPartOfName() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "Football goal", "Large", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, footballGoal, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters("foot", null);

        // Assert
        assertEquals(List.of(football, footballGoal), searchResult);
    }

    @Test
    void searchShouldIgnoreCaseOnName() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters("FOOTBALL", null);

        // Assert
        assertEquals(List.of(football), searchResult);
    }

    @Test
    void searchShouldFilterOnCategoryIgnoringCase() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);
        Equipment volvo = new Equipment(UUID.randomUUID(), "Volvo", "Car", "VEHICLE_CAR", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, guitar, volvo));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters(null, "music");

        // Assert
        assertEquals(List.of(guitar), searchResult);
    }

    @Test
    void searchShouldOnlyReturnItemsMatchingBothNameAndCategory() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment tennisRacket = new Equipment(UUID.randomUUID(), "Tennis racket", "Light", "SPORT", null, null, null, defaultDate, 12);
        Equipment tennisGame = new Equipment(UUID.randomUUID(), "Tennis game", "Board game", "GAMES", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, tennisRacket, tennisGame));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters("tennis", "sport");

        // Assert
        assertEquals(List.of(tennisRacket), searchResult);
    }

    @Test
    void searchShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters("xyz", null);

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    void searchShouldReturnEmptyListWhenNameMatchesButCategoryDoesNot() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> searchResult = equipmentService.searchEquipmentWithSeveralFilters("football", "vehicle");

        // Assert
        assertTrue(searchResult.isEmpty());
    }

    @Test
    void getEquipmentByNameShouldMatchPartOfNameIgnoringCase() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment footballGoal = new Equipment(UUID.randomUUID(), "Football goal", "Large", "SPORT", null, null, null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Acoustic", "MUSIC_INSTRUMENTS", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, footballGoal, guitar));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByName("FOOT");

        // Assert
        assertEquals(List.of(football, footballGoal), actual);
    }

    @Test
    void getEquipmentByNameShouldThrowWhenNameIsNullOrBlank() {
        // Arrange
        EquipmentService equipmentService = new EquipmentService(mock(EquipmentRepository.class), mock(CategoryService.class), mock(ActivityService.class));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByName(null));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByName(""));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByName("   "));
    }

    @Test
    void getEquipmentByCategoryShouldMatchPartOfCategoryIgnoringCase() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", null, null, null, defaultDate, 12);
        Equipment volvo = new Equipment(UUID.randomUUID(), "Volvo", "Car", "VEHICLE_CAR", null, null, null, defaultDate, 12);
        Equipment bike = new Equipment(UUID.randomUUID(), "Bike", "Two wheels", "VEHICLE_BIKE", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, volvo, bike));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByCategory("vehicle");

        // Assert
        assertEquals(List.of(volvo, bike), actual);
    }

    @Test
    void getEquipmentByCategoryShouldThrowWhenCategoryIsNullOrBlank() {
        // Arrange
        EquipmentService equipmentService = new EquipmentService(mock(EquipmentRepository.class), mock(CategoryService.class), mock(ActivityService.class));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByCategory(null));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByCategory(""));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByCategory("   "));
    }

    @Test
    void getEquipmentByIdShouldThrowWhenIdIsNull() {
        // Arrange
        EquipmentService equipmentService = new EquipmentService(mock(EquipmentRepository.class), mock(CategoryService.class), mock(ActivityService.class));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> equipmentService.getEquipmentById(null));
    }

    @Test
    void getEquipmentByManufacturerShouldIgnoreCase() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment baseball = new Equipment(UUID.randomUUID(), "Baseball", "Small", "SPORT", "Nike", null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, baseball));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByManufacturer("adidas");

        // Assert
        assertEquals(List.of(football), actual);
    }

    @Test
    void getEquipmentByManufacturerShouldSkipEquipmentWithoutManufacturer() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment hammer = new Equipment(UUID.randomUUID(), "Hammer", "Heavy", "TOOLS", null, null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, hammer));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByManufacturer("Adidas");

        // Assert
        assertEquals(List.of(football), actual);
    }

    @Test
    void getEquipmentByManufacturerShouldReturnEmptyListWhenNoMatch() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByManufacturer("Puma");

        // Assert
        assertTrue(actual.isEmpty());
    }

    @Test
    void getEquipmentByManufacturerShouldMatchPartOfManufacturer() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment baseball = new Equipment(UUID.randomUUID(), "Baseball", "Small", "SPORT", "Nike", null, null, defaultDate, 12);

        when(repository.findAll()).thenReturn(List.of(football, baseball));

        EquipmentService equipmentService = new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        List<Equipment> actual = equipmentService.getEquipmentByManufacturer("adi");

        // Assert
        assertEquals(List.of(football), actual);
    }

    @Test
    void getEquipmentByManufacturerShouldThrowWhenManufacturerIsNullOrBlank() {
        // Arrange
        EquipmentService equipmentService = new EquipmentService(mock(EquipmentRepository.class), mock(CategoryService.class), mock(ActivityService.class));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByManufacturer(null));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByManufacturer(""));
        assertThrows(IllegalArgumentException.class, () -> equipmentService.getEquipmentByManufacturer("   "));
    }

    @Test
    void getEquipmentSortedByNameShouldReturnEquipmentInAlphabeticalOrder() {
        // Arrange
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();

        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment baseball = new Equipment(UUID.randomUUID(), "Baseball", "Small", "SPORT", "Nike", null, null, defaultDate, 12);
        Equipment car = new Equipment(UUID.randomUUID(), "Volvo", "Red Volvo V70", "CAR", "Volvo", "Berners", null, defaultDate, 12);

        equipmentRepository.save(football);
        equipmentRepository.save(baseball);
        equipmentRepository.save(car);
        // Act
        List<Equipment> result = equipmentService.getEquipmentSortedByName();
        // Assert
        assertEquals(3, result.size());
        assertEquals("Baseball", result.get(0).getName());
        assertEquals("Football", result.get(1).getName());
        assertEquals("Volvo", result.get(2).getName());
    }

    @Test
    void getEquipmentSortedByNameShouldNotModifyRepositoryOrder() {
        // Arrange
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();

        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment baseball = new Equipment(UUID.randomUUID(), "Baseball", "Small", "SPORT", "Nike", null, null, defaultDate, 12);
        Equipment car = new Equipment(UUID.randomUUID(), "Volvo", "Red Volvo V70", "CAR", "Volvo", "Berners", null, defaultDate, 12);

        equipmentRepository.save(football);
        equipmentRepository.save(baseball);
        equipmentRepository.save(car);

        List<Equipment> originalOrder = equipmentRepository.findAll();
        // Act
        List<Equipment> result = equipmentService.getEquipmentSortedByName();
        // Assert
        assertEquals(originalOrder, equipmentRepository.findAll());
        assertEquals(3, result.size());
        assertEquals("Baseball", result.get(0).getName());
        assertEquals("Football", result.get(1).getName());
        assertEquals("Volvo", result.get(2).getName());
    }

    @Test
    void getEquipmentSortedByCategoryShouldReturnEquipmentInCategoryOrder() {
        // Arrange
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();

        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment baseball = new Equipment(UUID.randomUUID(), "Baseball", "Small", "SPORT", "Nike", null, null, defaultDate, 12);
        Equipment car = new Equipment(UUID.randomUUID(), "Volvo", "Red Volvo V70", "CAR", "Volvo", "Berners", null, defaultDate, 12);

        equipmentRepository.save(football);
        equipmentRepository.save(baseball);
        equipmentRepository.save(car);
        // Act
        List<Equipment> result = equipmentService.getEquipmentSortedByCategory();
        // Assert
        assertEquals(3, result.size());
        assertEquals("CAR", result.get(0).getCategory());
        assertEquals("SPORT", result.get(1).getCategory());
        assertEquals("SPORT", result.get(2).getCategory());
    }

    @Test
    void getEquipmentSortedByCategoryAndNameShouldSortByBothFields() {
        // Arrange
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();

        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));
        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment baseball = new Equipment(UUID.randomUUID(), "Baseball", "Small", "SPORT", "Nike", null, null, defaultDate, 12);
        Equipment car = new Equipment(UUID.randomUUID(), "Volvo", "Red Volvo V70", "CAR", "Volvo", "Berners", null, defaultDate, 12);

        equipmentRepository.save(football);
        equipmentRepository.save(baseball);
        equipmentRepository.save(car);
        // Act
        List<Equipment> result = equipmentService.getEquipmentSortedByCategoryAndName();
        // Assert
        assertEquals(3, result.size());
        assertEquals("CAR", result.get(0).getCategory());
        assertEquals("SPORT", result.get(1).getCategory());
        assertEquals("SPORT", result.get(2).getCategory());
        assertEquals("Volvo", result.get(0).getName());
        assertEquals("Baseball", result.get(1).getName());
        assertEquals("Football", result.get(2).getName());
    }

    @Test
    void getEquipmentSortedByManufacturerShouldPlaceUnknownLast() {
        // Arrange
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();

        CategoryService categoryService = new CategoryService(categoryRepository, new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        Equipment football = new Equipment(UUID.randomUUID(), "Football", "Round", "SPORT", "Adidas", null, null, defaultDate, 12);
        Equipment baseball = new Equipment(UUID.randomUUID(), "Baseball", "Small", "SPORT", "Nike", null, null, defaultDate, 12);
        Equipment car = new Equipment(UUID.randomUUID(), "Volvo", "Red Volvo V70", "CAR", null, "Berners", null, defaultDate, 12);
        Equipment guitar = new Equipment(UUID.randomUUID(), "Guitar", "Electric guitar", "MUSIC_INSTRUMENTS", "Fender", null, null, defaultDate, 12);
        Equipment bike = new Equipment(UUID.randomUUID(), "Mountain Bike", "Bicycle", "SPORT", "Yamaha", null, null, defaultDate, 12);

        equipmentRepository.save(bike);
        equipmentRepository.save(football);
        equipmentRepository.save(baseball);
        equipmentRepository.save(car);
        equipmentRepository.save(guitar);
        // Act
        List<Equipment> result = equipmentService.getEquipmentSortedByManufacturer();
        // Assert
        assertEquals(5, result.size());
        assertEquals("Adidas", result.get(0).getManufacturer());
        assertEquals("Fender", result.get(1).getManufacturer());
        assertEquals("Nike", result.get(2).getManufacturer());
        assertEquals("Yamaha", result.get(3).getManufacturer());
        assertEquals(Equipment.UNKNOWN, result.get(4).getManufacturer());
    }

    @Test
    void shouldSearchEquipmentUsingPredicate() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);

        Equipment football = new Equipment(
                UUID.randomUUID(), "Football", "Round",
                "SPORT", "Adidas", null, null, defaultDate, 12
        );

        Equipment guitar = new Equipment(
                UUID.randomUUID(), "Guitar", "Acoustic",
                "MUSIC", "Fender", null, null, defaultDate, 12
        );

        when(repository.findAll()).thenReturn(List.of(football, guitar));

        EquipmentService service =
                new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        Predicate<Equipment> filter = EquipmentPredicates.manufacturerContains("Adidas");

        List<Equipment> result = service.searchEquipment(filter);

        // Assert
        assertEquals(List.of(football), result);
    }

    @Test
    void shouldCombinePredicatesUsingAnd() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);

        Equipment football = new Equipment(
                UUID.randomUUID(), "Football", "Round",
                "SPORT", "Adidas", null, null, defaultDate, 12
        );

        Equipment guitar = new Equipment(
                UUID.randomUUID(), "Guitar", "Acoustic",
                "MUSIC", "Adidas", null, null, defaultDate, 12
        );

        when(repository.findAll()).thenReturn(List.of(football, guitar));

        EquipmentService service =
                new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        Predicate<Equipment> isAdidas = EquipmentPredicates.manufacturerContains("Adidas");

        Predicate<Equipment> isSport = EquipmentPredicates.categoryContains("SPORT");

        List<Equipment> result =
                service.searchEquipment(isAdidas.and(isSport));

        // Assert
        assertEquals(List.of(football), result);
    }

    @Test
    void shouldCombinePredicatesUsingOr() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);

        Equipment football = new Equipment(
                UUID.randomUUID(), "Football", "Round",
                "SPORT", "Adidas", null, null, defaultDate, 12
        );

        Equipment guitar = new Equipment(
                UUID.randomUUID(), "Guitar", "Acoustic",
                "MUSIC", "Fender", null, null, defaultDate, 12
        );

        Equipment car = new Equipment(
                UUID.randomUUID(), "Volvo", "Car",
                "VEHICLE_CAR", "Volvo", null, null, defaultDate, 12
        );

        when(repository.findAll()).thenReturn(List.of(football, guitar, car));

        EquipmentService service =
                new EquipmentService(repository, mock(CategoryService.class), new ActivityService(new InMemoryActivityRepository()));

        // Act
        Predicate<Equipment> isAdidas = EquipmentPredicates.manufacturerContains("Adidas");

        Predicate<Equipment> isMusic = EquipmentPredicates.categoryContains("MUSIC");

        List<Equipment> result =
                service.searchEquipment(isAdidas.or(isMusic));

        // Assert
        assertEquals(List.of(football, guitar), result);
    }

    @Test
    void shouldReturnEquipmentWhenIdExists() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        Equipment expected = equipmentService.createEquipment(
                defaultUser, "Fotboll", "Round", "SPORT", null, null, null,
                LocalDate.of(1970, 1, 1), 12);

        // Act
        Equipment result = equipmentService.getEquipmentById(expected.getId());

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void shouldThrowEquipmentNotFoundExceptionWhenEquipmentDoesNotExist() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        UUID id = UUID.randomUUID();

        // Act & Assert
        assertThrows(EquipmentNotFoundException.class, () ->
                equipmentService.getEquipmentById(id));
    }

    @Test
    void shouldThrowExceptionWhenEquipmentIdIsNull() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> equipmentService.getEquipmentById(null));
    }

    @Test
    void decommissionEquipmentShouldChangeStatusToDecommissionedAndPreventFurtherChanges() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository(), new ActivityService(new InMemoryActivityRepository()));
        EquipmentService equipmentService = new EquipmentService(repository, categoryService, new ActivityService(new InMemoryActivityRepository()));

        Equipment equipment = equipmentService.createEquipment(
                defaultUser, "Drill", "Cordless", "SPORT",
                "Makita", null, null, LocalDate.of(2020, 1, 1), 12
        );

        // Act
        Equipment decommissioned = equipmentService.decommissionEquipment(defaultUser, equipment.getId());

        // Assert
        assertEquals(EquipmentStatus.DECOMMISSIONED, decommissioned.getStatus());
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsAvailable(defaultUser, equipment.getId()));
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markAsBooked(defaultUser, equipment.getId()));
        assertThrows(IllegalStateException.class, () ->
                equipmentService.markUnderMaintenance(defaultUser, equipment.getId()));
    }

    @Test
    void getEquipmentWithExpiredWarrantyShouldReturnOnlyExpiredItems() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        LocalDate referenceDate = LocalDate.of(2026, 6, 1);

        // Expired warranty (purchased 2024-01-01 + 12 months -> expires 2025-01-01)
        Equipment expiredEquipment = new Equipment(
                UUID.randomUUID(), "Old Drill", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.AVAILABLE,
                LocalDate.of(2024, 1, 1), 12
        );
        // Active warranty (purchased 2026-01-01 + 12 months -> expires 2027-01-01)
        Equipment validEquipment = new Equipment(
                UUID.randomUUID(), "New Drill", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.AVAILABLE,
                LocalDate.of(2026, 1, 1), 12
        );
        // Unknown purchase date (should not be treated as expired)
        Equipment unknownPurchaseDate = new Equipment(
                UUID.randomUUID(), "Mystery Drill", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.AVAILABLE,
                null, 12
        );

        when(repository.findAll()).thenReturn(List.of(expiredEquipment, validEquipment, unknownPurchaseDate));
        EquipmentService service = new EquipmentService(repository, mock(CategoryService.class), mock(ActivityService.class));

        // Act
        List<Equipment> result = service.getEquipmentWithExpiredWarranty(referenceDate);

        // Assert
        assertEquals(List.of(expiredEquipment), result);
    }

    @Test
    void getEquipmentRequiringDecommissioningShouldExcludeAlreadyDecommissionedOrRetired() {
        // Arrange
        EquipmentRepository repository = mock(EquipmentRepository.class);
        LocalDate referenceDate = LocalDate.of(2026, 6, 1);
        LocalDate expiredPurchaseDate = LocalDate.of(2024, 1, 1);

        Equipment availableExpired = new Equipment(
                UUID.randomUUID(), "Drill 1", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.AVAILABLE,
                expiredPurchaseDate, 12
        );
        Equipment maintenanceExpired = new Equipment(
                UUID.randomUUID(), "Drill 2", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.MAINTENANCE,
                expiredPurchaseDate, 12
        );
        Equipment alreadyDecommissioned = new Equipment(
                UUID.randomUUID(), "Drill 3", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.DECOMMISSIONED,
                expiredPurchaseDate, 12
        );
        Equipment alreadyRetired = new Equipment(
                UUID.randomUUID(), "Drill 4", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.RETIRED,
                expiredPurchaseDate, 12
        );
        Equipment activeWarranty = new Equipment(
                UUID.randomUUID(), "Drill 5", "Desc", "TOOLS",
                "Makita", null, null, EquipmentStatus.AVAILABLE,
                LocalDate.of(2026, 1, 1), 12
        );

        when(repository.findAll()).thenReturn(List.of(
                availableExpired, maintenanceExpired, alreadyDecommissioned, alreadyRetired, activeWarranty
        ));
        EquipmentService service = new EquipmentService(repository, mock(CategoryService.class), mock(ActivityService.class));

        // Act
        List<Equipment> result = service.getEquipmentRequiringDecommissioning(referenceDate);

        // Assert
        assertEquals(List.of(availableExpired, maintenanceExpired), result);
    }

    @Test
    void warrantyAnalysisMethodsShouldThrowWhenReferenceDateIsNull() {
        // Arrange
        EquipmentService service = new EquipmentService(mock(EquipmentRepository.class), mock(CategoryService.class), mock(ActivityService.class));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> service.getEquipmentWithExpiredWarranty(null));
        assertThrows(NullPointerException.class, () -> service.getEquipmentRequiringDecommissioning(null));
    }

}
