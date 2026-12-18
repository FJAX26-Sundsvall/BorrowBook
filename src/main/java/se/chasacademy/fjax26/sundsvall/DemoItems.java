package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.service.BookingService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

        UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
        User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

        equipmentService.createEquipment(defaultUser,"OverDueItem", "DelayedItem", "SPORT", "Sleepy", "Alert AB", null, LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Football", "Round ball", "SPORT", "Adidas", "Unisport", Map.of("size", "M"), LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Baseball", "Small and hard ball", "SPORT", "Nike", "Sports Wholesaler", Map.of("size", "M"), LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Mazda", "Reliable car", "VEHICLE_CAR", "Mazda", "Auto Center", Map.of("color", "Red"), LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Volvo", "Comfortable car", "VEHICLE_CAR", "Volvo", "Auto Center", Map.of("color", "Blue"), LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Yamaha Drums", "Drum kit", "MUSIC_INSTRUMENTS", "Yamaha", "Music Store", Map.of("size", "Large"), LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Gibson Guitar", "Electric guitar", "MUSIC_INSTRUMENTS", "Gibson", "Music Store", Map.of("size", "Medium"), LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Baseball", "Round ball", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Mazda", "Reliable car", "VEHICLE_CAR", "Mazda", null, Map.of("color", "White", "doors", 5), LocalDate.of(1970, 1, 1), 12);
        equipmentService.createEquipment(defaultUser, "Yamaha Drums", "Drum kit", "MUSIC_INSTRUMENTS", null, null, null, LocalDate.of(1970, 1, 1), 12);

        equipmentService.markUnderMaintenance(
                defaultUser, equipmentService.getEquipmentByName("Mazda").getFirst().getId()
        );

        userService.createUser(defaultUser, "Kalle", "email1@example.com, 0701234567", UserRole.MEMBER);
        userService.createUser(defaultUser, "Mr Admin", "email2@example.com, 0701234567", UserRole.ADMIN);
        userService.createUser(defaultUser, "Mr Leader", "email3@example.com, 0701234567", UserRole.LEADER);
        userService.createUser(defaultUser, "Mr Sleepy", "info@www.com", UserRole.MEMBER);

        Equipment overDueItem = equipmentService.getEquipmentByName("overDueItem").getFirst();
        Equipment football = equipmentService.getEquipmentByName("Football").getFirst();
        User user = userService.getUsersByName("Kalle").getFirst();
        User admin = userService.getUsersByName("Mr Admin").getFirst();
        User userOverDue = userService.getUsersByName("Mr Sleepy").getFirst();
        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);
        LocalDateTime overDuedDate = bookingDate.minusDays(7);

        Booking overDueBooking = bookingService.createBooking(
                defaultUser,
                List.of(overDueItem),
                    userOverDue,
                    bookingDate.minusDays(10),
                    overDuedDate

            );

        bookingService.setBookingStatusBorrowed(defaultUser, overDueBooking, admin);

        Booking booking = bookingService.createBooking(
                defaultUser,
                List.of(football),
                user,
                bookingDate,
                dueDate
        );

        bookingService.returnBooking(defaultUser, booking.id());

        for (int i = 0; i < 2; i++) {
            Booking extraBooking = bookingService.createBooking(
                    defaultUser,
                    List.of(football),
                    user,
                    bookingDate,
                    dueDate
            );

            bookingService.returnBooking(defaultUser, extraBooking.id());
        }

        Equipment mazda = equipmentService.getEquipmentByName("Mazda").get(1);

        for (int i = 0; i < 2; i++) {
            Booking mazdaBooking = bookingService.createBooking(
                    defaultUser,
                    List.of(mazda),
                    user,
                    bookingDate,
                    dueDate
            );

            bookingService.returnBooking(defaultUser, mazdaBooking.id());
        }

        Equipment guitar = equipmentService.getEquipmentByName("Gibson Guitar").getFirst();

        Booking guitarBooking = bookingService.createBooking(
                defaultUser,
                List.of(guitar),
                user,
                bookingDate,
                dueDate
        );

        bookingService.returnBooking(defaultUser, guitarBooking.id());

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
