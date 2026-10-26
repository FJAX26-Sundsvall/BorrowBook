package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.BookingService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.time.LocalDateTime;
import java.util.UUID;

public class DemoItems {

    EquipmentService equipmentService;
    CategoryService categoryService;
    UserService userService;
    BookingService bookingService;

    public DemoItems(EquipmentService equipmentService,
                     CategoryService categoryService,
                     UserService userService,
                     BookingService bookingService) {

        this.equipmentService = equipmentService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.bookingService = bookingService;
    }

    public void demoItems() {

        UUID fakeId = UUID.randomUUID();
        UUID fakeId2 = UUID.randomUUID();
        UUID fakeId3 = UUID.randomUUID();

        categoryService.createCategory("BALL", "Ball", fakeId);
        categoryService.createCategory("VEHICLE", "Vehicle", fakeId2);
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", fakeId3);

        equipmentService.createEquipment("Fotboll", "rund", "BALL");
        equipmentService.createEquipment("Baseboll", "liten och hård", "BALL");
        equipmentService.createEquipment("Mazda", "Zoomzoom", "VEHICLE");
        equipmentService.createEquipment("Volvo", "Bra bil", "VEHICLE");
        equipmentService.createEquipment("Yamaha trummor", "Bangbang", "MUSIC_INSTRUMENTS");
        equipmentService.createEquipment("Gibson Gitarr", "Plinkplonk", "MUSIC_INSTRUMENTS");
        equipmentService.createEquipment("Soccer ball", "round", "BALL");
        equipmentService.createEquipment("Mazda", "Zoomzoom", "VEHICLE");
        equipmentService.createEquipment("Yamaha drums", "Bangbang", "MUSIC_INSTRUMENTS");

        equipmentService.getEquipmentByName("Mazda")
                .getFirst()
                .setAvailable(false);

        userService.createUser("Kalle", "gemäjl.com, 0701234567", UserRole.MEMBER);
        userService.createUser("Mr Admin", "gemäjl.com, 0701234567", UserRole.ADMIN);
        userService.createUser("Mr Leader", "gemäjl.com, 0701234567", UserRole.LEADER);

        Equipment football = equipmentService.getEquipmentByName("Fotboll").getFirst();
        User user = userService.getUsersByName("Kalle").getFirst();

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

        Equipment mazda = equipmentService.getEquipmentByName("Mazda").getFirst();

        for (int i = 0; i < 2; i++) {
            Booking mazdaBooking = bookingService.createBooking(
                    mazda,
                    user,
                    bookingDate,
                    dueDate
            );

            bookingService.returnBooking(mazdaBooking.id());
        }

        Equipment guitar = equipmentService.getEquipmentByName("Gibson Gitarr").getFirst();

        Booking guitarBooking = bookingService.createBooking(
                guitar,
                user,
                bookingDate,
                dueDate
        );

        bookingService.returnBooking(guitarBooking.id());
    }

    public void removeSome() {

        equipmentService.getEquipmentByName("Soccer Ball")
                .stream()
                .findFirst()
                .ifPresent(equipment -> equipmentService.removeEquipment(equipment.getId())
                );

        userService.getUsersByName("Kalle")
                .stream()
                .findFirst()
                .ifPresent(user -> userService.removeUser(user.getId())
                );

        categoryService.getCategoryByName("Music Instrument")
                .stream()
                .findFirst()
                .ifPresent(category -> categoryService.removeCategory(category.idName())
                );
    }
}