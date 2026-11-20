package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.repository.json.*;
import se.chasacademy.fjax26.sundsvall.service.*;

import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.UUID;

import static se.chasacademy.fjax26.sundsvall.util.DateFormatter.DATE_FORMATTER;

public class Main {

    static void main(String[] args) {

        try {
            EquipmentRepository equipmentRepository;
            BookingRepository bookingRepository;
            CategoryRepository categoryRepository;
            UserRepository userRepository;
            ActivityRepository activityRepository;

            if (args.length > 0 && args[0].equals("JSON")) {
                IO.println("\nUsing JSON repositories...\n");
                equipmentRepository = new JsonEquipmentRepository(Path.of("equipment.json"));
                bookingRepository = new JsonBookingRepository(Path.of("bookings.json"));
                categoryRepository = new JsonCategoryRepository(Path.of("categories.json"));
                userRepository = new JsonUserRepository(Path.of("users.json"));
                activityRepository = new JsonActivityRepository(Path.of("activity_log.json"));
            } else {
                IO.println("\nUsing InMemory repositories...\n");
                equipmentRepository = new InMemoryEquipmentRepository();
                categoryRepository = new InMemoryCategoryRepository();
                bookingRepository = new InMemoryBookingRepository();
                userRepository = new InMemoryUserRepository();
                activityRepository = new InMemoryActivityRepository();
            }

            CategoryService categoryService = new CategoryService(categoryRepository);
            ActivityService activityService = new ActivityService(activityRepository);
            BookingEventPublisher bookingEventPublisher = new BookingEventPublisher();
            EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
            EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(bookingRepository, equipmentService);
            BookingService bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher);
            UserService userService = new UserService(userRepository, equipmentService);

            bookingEventPublisher.addListener(event ->
                    IO.println(DATE_FORMATTER.format(event.loggedAtTime()) + " - " + event.type() + ": "
                            + userService.getUserById(event.customerId()).getName() + " – " + event.itemNames()));


            DemoItems demoItems = new DemoItems(
                    equipmentService,
                    categoryService,
                    userService,
                    bookingService);

            demoItems.demoItems();

            bookingService.checkOverdueBookings().forEach(booking -> {

                String itemNames = booking.itemIds().stream()
                        .map(equipmentService::getEquipmentById)
                        .map(Equipment::getName)
                        .collect(Collectors.joining(", "));

                //Just for demoOutput
                String overDueString = "OVERDUE: " +
                        itemNames + ", " +
                        userService.getUserById(booking.customerId()).getName() + ", " +
                        DATE_FORMATTER.format(booking.bookingDate()) + ", " +
                        DATE_FORMATTER.format(booking.dueDate()) + ", " +
                        booking.status();
                IO.println(overDueString);

            });


            PrintOutAllThroughServicesFromRepositories.printOutAll(
                    equipmentService,
                    userService,
                    categoryService,
                    statisticsService
            );

            // ======================== //
            //       Activity Demo ~    //
            // ======================== //
            User admin = new User(UUID.randomUUID(), "Admin", "073 073 07 30", UserRole.ADMIN);
            User notAdmin = new User(UUID.randomUUID(), "NotAdmin", "073 073 07 30", UserRole.MEMBER);

            IO.println("Activities: ");
            activityService.getFormattedActivities(admin)
                     .forEach(IO::println);

            try {
                activityService.getFormattedActivities(notAdmin);
            } catch (SecurityException e) {}

            IO.println("=".repeat(90));
            IO.println("Activities updated after unauthorized attempt:");
            activityService.getFormattedActivities(admin)
                    .forEach(IO::println);

            IO.println("=".repeat(90));


            // ============================ //
            // Activity Demo genon Events ~ //
            // ============================ //
/*
            Equipment activityDemoEquipment = equipmentService.createEquipment("Activity Demo Equipment", );

            bookingService.createBooking()

            bookingEventPublisher.addListener(event ->
                    activityService.logActivity()
            );

 */

        } catch (StorageException e) {
            IO.println("STORAGE ERROR: " + e.getMessage());
        }
    }
}
