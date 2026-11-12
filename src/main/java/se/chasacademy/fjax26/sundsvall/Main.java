package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.service.*;

import java.time.Clock;

import static se.chasacademy.fjax26.sundsvall.util.DateFormatter.DATE_FORMATTER;

public class Main {

    static void main() {
        Clock clock = Clock.systemUTC();
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        ActivityRepository activityRepository = new InMemoryActivityRepository();

        CategoryService categoryService = new CategoryService(categoryRepository);
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        ActivityService activityService = new ActivityService(activityRepository);

        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(bookingRepository, equipmentService);
        BookingService bookingService = new BookingService(bookingRepository, activityService, equipmentService, clock);
        UserService userService = new UserService(userRepository, equipmentService);

        bookingService.addListener(event ->
                IO.println(DATE_FORMATTER.format(event.loggedAtTime()) + " - " + event.type() + ": "
                        + userService.getUserById(event.customerId()).getName() + " – " + event.itemName()));


        DemoItems demoItems = new DemoItems(
                equipmentService,
                categoryService,
                userService,
                bookingService);

        demoItems.demoItems();

        bookingService.checkOverdueBookings().forEach(booking -> {

            //Just for demoOutput
            String overDueString = "OVERDUE: " +
                    equipmentService.getEquipmentById(booking.itemId()).getName() + ", " +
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
    }
}
