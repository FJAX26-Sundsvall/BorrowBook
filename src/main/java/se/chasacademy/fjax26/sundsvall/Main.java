package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;
import se.chasacademy.fjax26.sundsvall.exceptions.UnauthorizedAccessException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.repository.json.*;
import se.chasacademy.fjax26.sundsvall.service.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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
                equipmentRepository = new JsonEquipmentRepository(Path.of("data", "equipment.json"));
                bookingRepository = new JsonBookingRepository(Path.of("data", "bookings.json"));
                categoryRepository = new JsonCategoryRepository(Path.of("data", "categories.json"));
                userRepository = new JsonUserRepository(Path.of("data", "users.json"));
                activityRepository = new JsonActivityRepository(Path.of("data", "activity_log.json"));
            } else {
                IO.println("\nUsing InMemory repositories...\n");
                equipmentRepository = new InMemoryEquipmentRepository();
                categoryRepository = new InMemoryCategoryRepository();
                bookingRepository = new InMemoryBookingRepository();
                userRepository = new InMemoryUserRepository();
                activityRepository = new InMemoryActivityRepository();
            }

            ActivityService activityService = new ActivityService(activityRepository);
            CategoryService categoryService = new CategoryService(categoryRepository, activityService);
            BookingEventPublisher bookingEventPublisher = new BookingEventPublisher();
            EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService, activityService);
            UserService userService = new UserService(userRepository, equipmentService, activityService);
            BookingService bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher);
            EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(bookingService, equipmentService);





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
            UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
            User demoUser = new User(defaultID, "DemoUser", "DemoContact@demo.demo", UserRole.ADMIN);
            User admin = userService.createUser(demoUser, "Admin", "admin@borrowbook.com", UserRole.ADMIN);
            User leader = userService.createUser(admin,"Leader", "leader@borrowbook.com", UserRole.LEADER);
            User member = userService.createUser(admin,"Member", "member@borrowbook.com", UserRole.MEMBER);

            User currentUser = admin;

            IO.println("Activities: ");
            activityService.getFormattedActivities(admin)
                     .forEach(IO::println);

            try {
                currentUser = leader;
                activityService.getFormattedActivities(currentUser);

                currentUser = member;
                activityService.getFormattedActivities(currentUser);
            } catch (UnauthorizedAccessException e) {}

            IO.println("=".repeat(90));
            IO.println("Activities updated after unauthorized attempt:");
            activityService.getFormattedActivities(admin)
                    .forEach(IO::println);

            IO.println("=".repeat(90));


            Category demoCategory = categoryService.createCategory(demoUser, "DEMO", "DemoCategory", currentUser.getId(), null);
            Equipment activityDemoEquipment = equipmentService.createEquipment(demoUser, "Activity Demo Equipment", "DemoDesc", demoCategory.id(), "DemoManu", "DemoSupplier", null, LocalDate.of(1970, 1, 1), 12);


            currentUser = admin;
            Booking demoBooking = bookingService.createBooking(currentUser, List.of(activityDemoEquipment), member, LocalDateTime.now(), LocalDateTime.now().plusDays(2));

            currentUser = member;
            try {
                bookingService.cancelBooking(currentUser, demoBooking.id());
            } catch (UnauthorizedAccessException e) {}

            activityService.getFormattedActivities(admin)
                    .forEach(IO::println);

        } catch (StorageException e) {
            IO.println("STORAGE ERROR: " + e.getMessage());
        }
    }
}
