package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.service.*;

import java.time.Clock;
import java.time.ZoneId;
import java.util.List;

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

        EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(bookingRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        BookingService bookingService = new BookingService(bookingRepository, activityService, equipmentService, clock);
        UserService userService = new UserService(userRepository, equipmentService);

        bookingService.addListener(event ->
                IO.println(event.loggedAtTime().atZone(ZoneId.systemDefault()) + " - " + event.type() + ": "
                        + userService.getUserById(event.customerId()).getName() + " – " + event.itemName()));


        DemoItems demoItems = new DemoItems(
                equipmentService,
                categoryService,
                userService,
                bookingService);

        demoItems.demoItems();

        bookingService.checkOverdueBookings().stream()
                .forEach(booking -> {

                    StringBuilder sb = new StringBuilder();
                    sb.append("OVERDUE: ");
                    sb.append(equipmentService.getEquipmentById(booking.itemId()).getName() + ", ");
                    sb.append(userService.getUserById(booking.customerId()).getName() + ", ");
                    sb.append(booking.bookingDate() + ", ")

                });



        PrintOutAllThroughServicesFromRepositories.printOutAll(
                equipmentService,
                userService,
                categoryService,
                statisticsService
        );
    }
}
