package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.BookingService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.time.LocalDateTime;
import java.util.Map;

public class DemoItems {

    EquipmentService equipmentService;
    CategoryService categoryService;
    UserService userService;
    BookingService bookingService;

    public DemoItems(
            EquipmentService equipmentService,
            CategoryService categoryService,
            UserService userService,
            BookingService bookingService
    ) {
        this.equipmentService = equipmentService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.bookingService = bookingService;
    }

    public void demoItems() {

        // Initial categories are seeded in InMemoryCategoryRepository: seedInitialCategories()

        equipmentService.createEquipment("Football", "Round ball", "SPORT", "Adidas", "Unisport", Map.of("size", "M"));
        equipmentService.createEquipment("Baseball", "Small and hard ball", "SPORT", "Nike", "Sports Wholesaler", Map.of("size", "M"));
        equipmentService.createEquipment("Mazda", "Reliable car", "VEHICLE_CAR", "Mazda", "Auto Center", Map.of("color", "Red"));
        equipmentService.createEquipment("Volvo", "Comfortable car", "VEHICLE_CAR", "Volvo", "Auto Center", Map.of("color", "Blue"));
        equipmentService.createEquipment("Yamaha Drums", "Drum kit", "MUSIC_INSTRUMENTS", "Yamaha", "Music Store", Map.of("size", "Large"));
        equipmentService.createEquipment("Gibson Guitar", "Electric guitar", "MUSIC_INSTRUMENTS", "Gibson", "Music Store", Map.of("size", "Medium"));
        equipmentService.createEquipment("Baseball", "Round ball", "SPORT", null, null, null);
        equipmentService.createEquipment("Mazda", "Reliable car", "VEHICLE_CAR", "Mazda", null, Map.of("color", "White", "doors", 5));
        equipmentService.createEquipment("Yamaha Drums", "Drum kit", "MUSIC_INSTRUMENTS", null, null, null);

        equipmentService.markUnderMaintenance(
                SearchService.getByName(equipmentService, "Mazda").getFirst().getId()
        );

        userService.createUser("Kalle", "email@example.com, 0701234567", UserRole.MEMBER);
        userService.createUser("Mr Admin", "email@example.com, 0701234567", UserRole.ADMIN);
        userService.createUser("Mr Leader", "email@example.com, 0701234567", UserRole.LEADER);

        Equipment football = SearchService.getByName(equipmentService, "Football").getFirst();
        User user = SearchService.getByName(userService, "Kalle").getFirst();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking booking = bookingService.createBooking(
                football,
                user,
                bookingDate,
                dueDate
        );

        bookingService.returnBooking(booking.id());

        for (int i = 0; i < 2; i++) {
            Booking extraBooking = bookingService.createBooking(
                    football,
                    user,
                    bookingDate,
                    dueDate
            );

            bookingService.returnBooking(extraBooking.id());
        }

        Equipment mazda = SearchService.getByName(equipmentService, "Mazda").getFirst();

        for (int i = 0; i < 2; i++) {
            Booking mazdaBooking = bookingService.createBooking(
                    mazda,
                    user,
                    bookingDate,
                    dueDate
            );

            bookingService.returnBooking(mazdaBooking.id());
        }

        Equipment guitar = SearchService.getByName(equipmentService, "Gibson Guitar").getFirst();

        Booking guitarBooking = bookingService.createBooking(
                guitar,
                user,
                bookingDate,
                dueDate
        );

        bookingService.returnBooking(guitarBooking.id());
    }

    public void removeSome() {
        SearchService.getByName(equipmentService, "Soccer Ball")
                .stream()
                .findFirst()
                .ifPresent(equipment -> equipmentService.removeEquipment(equipment.getId()));

        SearchService.getByName(userService, "Kalle")
                .stream()
                .findFirst()
                .ifPresent(user -> userService.removeUser(user.getId()));

        SearchService.getByName(categoryService, "Music Instrument")
                .stream()
                .findFirst()
                .ifPresent(category -> categoryService.removeCategory(category.id()));
    }
}
