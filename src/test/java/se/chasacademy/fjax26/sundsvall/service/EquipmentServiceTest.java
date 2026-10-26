package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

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
        assertEquals("SPORT", actual.getCategoryId());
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
    void shouldGetEquipmentById() {
        // Arrange
        InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
        CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
        EquipmentService equipmentService = new EquipmentService(repository, categoryService);
        Equipment expected = equipmentService.createEquipment("Fotboll", "Round", "SPORT", null, null, null);

        // Act
        Equipment actual = equipmentService.getEquipmentById(expected.getId());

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
        assertNull(equipmentService.getEquipmentById(expectedRemoved.getId()));
        assertNotNull(equipmentService.getEquipmentById(expectedRemaining.getId()));
    }

    @Test
    void shouldGetEquipmentByName() {
         // Arrange
         InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
         CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
         EquipmentService equipmentService = new EquipmentService(repository, categoryService);
         equipmentService.createEquipment("Fotball", "Round", "SPORT", null, null, null);

         // Act
        String actual = equipmentService.getEquipmentByName("Fotball").get(0).getName();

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
    List<Equipment> actual = equipmentService.getEquipmentByCategory("VEHICLE_CAR");

        // Assert

        assertEquals(1, actual.size());
        assertEquals("Volvo", actual.get(0).getName());
        assertEquals("VEHICLE_CAR", equipmentService.getEquipmentByCategory("VEHICLE_CAR").get(0).getCategoryId());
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
    void getEquipmentByNameShouldReturnEmptyListWhenNoEquipment() {
         // Arrange
         InMemoryEquipmentRepository repository = new InMemoryEquipmentRepository();
         CategoryService categoryService = new CategoryService(new InMemoryCategoryRepository());
         EquipmentService equipmentService = new EquipmentService(repository, categoryService);

         // Act
         List<Equipment> actual = equipmentService.getEquipmentByName("Fotball");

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
         List<Equipment> actual = equipmentService.getEquipmentByName("Fotball");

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
}