package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.repository.json.*;
import se.chasacademy.fjax26.sundsvall.service.*;

import java.nio.file.Path;
import java.util.stream.Collectors;

import static se.chasacademy.fjax26.sundsvall.util.DateFormatter.DATE_FORMATTER;

public class Main {

    static void main() {

        try {
            EquipmentRepository equipmentRepository;
            BookingRepository bookingRepository;
            CategoryRepository categoryRepository;
            UserRepository userRepository;
            ActivityRepository activityRepository;

            boolean JsonRepo = false; // just a fast switch for running demo with json or inMemory repo, got tired of commenting : )
            if (JsonRepo) {
                equipmentRepository = new JsonEquipmentRepository(Path.of("equipment.json"));
                bookingRepository = new JsonBookingRepository(Path.of("bookings.json"));
                categoryRepository = new JsonCategoryRepository(Path.of("categories.json"));
                userRepository = new JsonUserRepository(Path.of("users.json"));
                activityRepository = new JsonActivityRepository(Path.of("activity_log.json"));
            } else {
                equipmentRepository = new InMemoryEquipmentRepository();
                categoryRepository = new InMemoryCategoryRepository();
                bookingRepository = new InMemoryBookingRepository();
                userRepository = new InMemoryUserRepository();
                activityRepository = new InMemoryActivityRepository();
            }

            CategoryService categoryService = new CategoryService(categoryRepository);
            ActivityService activityService = new ActivityService(activityRepository);

            EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
            EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(bookingRepository, equipmentService);
            BookingService bookingService = new BookingService(bookingRepository, activityService, equipmentService);
            UserService userService = new UserService(userRepository, equipmentService);

            bookingService.addListener(event ->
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
                        .map(equipment -> equipment.getName())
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
        } catch (StorageException e) {
            IO.println("STORAGE ERROR: " + e.getMessage());
        }
    }
}
