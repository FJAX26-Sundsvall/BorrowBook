package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;
import se.chasacademy.fjax26.sundsvall.presentation.EquipmentStatisticsPrinter;
import se.chasacademy.fjax26.sundsvall.service.EquipmentStatisticsService;

public class PrintOutAllThroughServicesFromRepositories {
    public static void printOutAll(
            EquipmentService equipmentService,
            UserService userService,
            CategoryService categoryService,
            EquipmentStatisticsService statisticsService) {
        IO.println("\nEquipment in Repo:\n");
        equipmentService.getAll().forEach(IO::println);
        IO.println("\nRegistered Users:\n");
        userService.getAll().forEach(IO::println);
        IO.println("\nCategories:\n");
        categoryService.getAll().forEach(IO::println);

        IO.println("\nMOST USED EQUIPMENT:\n");

        EquipmentStatisticsPrinter printer = new EquipmentStatisticsPrinter();

        String statistics = printer.formatStatistics(
                equipmentService.getAll(),
                statisticsService.getUsageCountByEquipment()
        );

        IO.println(statistics);
    }
}
