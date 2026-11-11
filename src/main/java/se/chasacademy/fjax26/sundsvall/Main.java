package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.service.*;

public class Main {

    static void main() {
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        ActivityRepository activityRepository = new InMemoryActivityRepository();

        CategoryService categoryService = new CategoryService(categoryRepository);
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        ActivityService activityService = new ActivityService(activityRepository);

        EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(bookingRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        BookingService bookingService = new BookingService(bookingRepository, activityService, equipmentService);
        UserService userService = new UserService(userRepository, equipmentService);

        bookingService.addListener(event ->
                IO.println(event.loggedAtTime() + " - " + event.type() + ": "
                        + userService.getUserById(event.customerId()) + " – " + event.itemName()));


        DemoItems demoItems = new DemoItems(
                equipmentService,
                categoryService,
                userService,
                bookingService);

        demoItems.demoItems();

        PrintOutAllThroughServicesFromRepositories.printOutAll(
                equipmentService,
                userService,
                categoryService,
                statisticsService
        );
    }
}
