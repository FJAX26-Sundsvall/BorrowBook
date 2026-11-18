package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.service.BookingService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.awt.print.Book;
import java.time.LocalDateTime;
import java.util.List;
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

        // Initial categories are seeded from CategorySeeder.seedInitialCategories()

        if (!equipmentService.getAll().isEmpty() || !userService.getAll().isEmpty()) {
            return;
        }

        equipmentService.createEquipment("OverDueItem", "DelayedItem", "SPORT", "Sleepy", "Alert AB", null);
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
                equipmentService.getEquipmentByName("Mazda").getFirst().getId()
        );

        userService.createUser("Kalle", "email@example.com, 0701234567", UserRole.MEMBER);
        userService.createUser("Mr Admin", "email@example.com, 0701234567", UserRole.ADMIN);
        userService.createUser("Mr Leader", "email@example.com, 0701234567", UserRole.LEADER);
        userService.createUser("Mr Sleepy", "info@www.com", UserRole.MEMBER);

        Equipment overDueItem = equipmentService.getEquipmentByName("overDueItem").getFirst();
        Equipment football = equipmentService.getEquipmentByName("Football").getFirst();
        User user = userService.getUsersByName("Kalle").getFirst();
        User admin = userService.getUsersByName("Mr Admin").getFirst();
        User userOverDue = userService.getUsersByName("Mr Sleepy").getFirst();
        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);
        LocalDateTime overDuedDate = bookingDate.minusDays(7);

        Booking overDueBooking = bookingService.createBooking(
                List.of(overDueItem),
                    userOverDue,
                    bookingDate.minusDays(10),
                    overDuedDate

            );

        bookingService.setBookingStatusBorrowed(overDueBooking, admin);

        Booking booking = bookingService.createBooking(
                List.of(football),
                user,
                bookingDate,
                dueDate
        );

        bookingService.returnBooking(booking.id());

        for (int i = 0; i < 2; i++) {
            Booking extraBooking = bookingService.createBooking(
                    List.of(football),
                    user,
                    bookingDate,
                    dueDate
            );

            bookingService.returnBooking(extraBooking.id());
        }

        Equipment mazda = equipmentService.getEquipmentByName("Mazda").get(1);

        for (int i = 0; i < 2; i++) {
            Booking mazdaBooking = bookingService.createBooking(
                    List.of(mazda),
                    user,
                    bookingDate,
                    dueDate
            );

            bookingService.returnBooking(mazdaBooking.id());
        }

        Equipment guitar = equipmentService.getEquipmentByName("Gibson Guitar").getFirst();

        Booking guitarBooking = bookingService.createBooking(
                List.of(guitar),
                user,
                bookingDate,
                dueDate
        );

        bookingService.returnBooking(guitarBooking.id());

        User leader = userService.getUsersByName("Mr Leader").getFirst();
        Equipment volvo = equipmentService.getEquipmentByName("Volvo").getFirst();

        userService.addEquipmentUUIDToFavorite(football.getId(), user);
        userService.addEquipmentUUIDToFavorite(guitar.getId(), user);
        // Same favorite again, should not be registered twice
        userService.addEquipmentUUIDToFavorite(football.getId(), user);

        userService.addEquipmentUUIDToFavorite(volvo.getId(), leader);
        userService.addEquipmentUUIDToFavorite(guitar.getId(), leader);
    }
}
