package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.presentation.EquipmentStatisticsPrinter;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentStatisticsService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;

public class PrintOutAllThroughServicesFromRepositories {

    public static void printOutAll(
            EquipmentService equipmentService,
            UserService userService,
            CategoryService categoryService,
            EquipmentStatisticsService statisticsService) {

        IO.println("========================================");
        IO.println("              BORROWBOOK");
        IO.println("========================================");

        printEquipment(equipmentService);
        printStatistics(equipmentService, statisticsService);
        printUsers(userService);
        printFavorites(userService, equipmentService);
        printCategories(categoryService);

        IO.println("========================================");
    }

    private static void printEquipment(EquipmentService equipmentService) {
        printHeader("1", "EQUIPMENT OVERVIEW");
        IO.println(formatEquipment(equipmentService));
    }

    static String formatEquipment(EquipmentService equipmentService) {
        List<Equipment> equipment = equipmentService.getAll();

        StringBuilder result = new StringBuilder();

        String format = "%-20s %-20s %-14s %-16s %-16s %-18s %s";

        result.append(String.format(
                format,
                "NAME",
                "CATEGORY",
                "STATUS",
                "MANUFACTURER",
                "SUPPLIER",
                "ATTRIBUTES",
                "ID"
        )).append("\n");

        result.repeat("-", 130).append("\n");

        equipment.forEach(item ->
            result.append(String.format(
                    format,
                    item.getName(),
                    item.getCategory(),
                    item.getStatus(),
                    item.getManufacturer(),
                    item.getSupplier(),
                    item.getAttributes(),
                    item.getId()
            )).append("\n")
        );

        result.repeat("-", 130).append("\n");
        result.append("Total equipment: ").append(equipment.size());

        return result.toString();
    }

    private static void printStatistics(
            EquipmentService equipmentService,
            EquipmentStatisticsService statisticsService) {

        printHeader("2", "EQUIPMENT USAGE STATISTICS");

        EquipmentStatisticsPrinter printer = new EquipmentStatisticsPrinter();

        String statistics = printer.formatStatistics(
                equipmentService.getAll(),
                statisticsService.getUsageCountByEquipment()
        );

        IO.println(statistics);
    }

    private static void printUsers(UserService userService) {
        printHeader("3", "REGISTERED USERS");
        userService.getAll().forEach(IO::println);
    }

    private static void printFavorites(UserService userService, EquipmentService equipmentService) {
        printHeader("4", "USER FAVORITES");
        IO.println(formatFavorites(userService, equipmentService));
    }

    static String formatFavorites(UserService userService, EquipmentService equipmentService) {
        StringBuilder result = new StringBuilder();

        userService.getAll().forEach(user -> {
            List<Equipment> favorites = userService.getUserFavorites(equipmentService, user);

            result.append(user.getName()).append(" (").append(favorites.size()).append(")\n");

            if (favorites.isEmpty()) {
                result.append("\t- No favorites\n");
            }

            favorites.forEach(item -> result.append("\t- ")
                    .append(item.getName())
                    .append(" [").append(item.getCategory()).append("]\n"));
        });

        return result.toString().stripTrailing();
    }

    private static void printCategories(CategoryService categoryService) {
        printHeader("5", "CATEGORIES");
        categoryService.getAll().forEach(IO::println);
    }

    private static void printHeader(String number, String title) {
        IO.println("\n[" + number + "] " + title);
        IO.println("----------------------------------------");
    }
}