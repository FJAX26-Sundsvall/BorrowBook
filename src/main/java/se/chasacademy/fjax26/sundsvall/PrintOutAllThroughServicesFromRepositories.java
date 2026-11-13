package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.presentation.EquipmentStatisticsPrinter;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentStatisticsService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;

/// Prints a complete console overview of the system (equipment, statistics, users, favorites, categories)
/// by reading everything through the service layer.
///
/// The `format*` methods build the text and are package-private so they can be unit tested;
/// the `print*` methods only add a header and write to the console.
public class PrintOutAllThroughServicesFromRepositories {

    /// Prevents instantiation; all members are static.
    private PrintOutAllThroughServicesFromRepositories() {}

    /// Prints the full report: a banner followed by the five numbered sections.
    ///
    /// @param equipmentService  Source of equipment.
    /// @param userService       Source of users and favorites.
    /// @param categoryService   Source of categories.
    /// @param statisticsService Source of usage counts.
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
        printFavorites(userService);
        printCategories(categoryService);

        IO.println("========================================");
    }

    /// Prints section 1, the equipment table.
    ///
    /// @param equipmentService Source of equipment.
    private static void printEquipment(EquipmentService equipmentService) {
        printHeader("1", "EQUIPMENT OVERVIEW");
        IO.println(formatEquipment(equipmentService));
    }

    /// Builds the equipment table as text.
    ///
    /// Layout: a fixed-width header row (name, category, status, manufacturer, supplier, attributes, ID),
    /// a dashed separator, one row per piece of equipment, another separator and a final
    /// `Total equipment: <n>` line.
    ///
    /// @param equipmentService Source of equipment.
    /// @return The formatted table.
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

    /// Prints section 2, usage statistics, using [EquipmentStatisticsPrinter].
    ///
    /// @param equipmentService  Source of equipment.
    /// @param statisticsService Source of usage counts.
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

    /// Prints section 3, one `User.toString()` per registered user.
    ///
    /// @param userService Source of users.
    private static void printUsers(UserService userService) {
        printHeader("3", "REGISTERED USERS");
        userService.getAll().forEach(IO::println);
    }

    /// Prints section 4, each user's favorites.
    ///
    /// @param userService Source of users and favorites.
    private static void printFavorites(UserService userService) {
        printHeader("4", "USER FAVORITES");
        IO.println(formatFavorites(userService));
    }

    /// Builds the favorites listing as text.
    ///
    /// For every user: a line `<name> (<count>)`, then one indented `- <equipment name> [<category>]` line
    /// per favorite, or `- No favorites` if the user has none. Trailing whitespace is stripped.
    ///
    /// @param userService Source of users and favorites.
    /// @return The formatted listing; empty if there are no users.
    static String formatFavorites(UserService userService) {
        StringBuilder result = new StringBuilder();

        userService.getAll().forEach(user -> {
            List<Equipment> favorites = userService.getUserFavorites(user);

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

    /// Prints section 5, one `Category.toString()` per category.
    ///
    /// @param categoryService Source of categories.
    private static void printCategories(CategoryService categoryService) {
        printHeader("5", "CATEGORIES");
        categoryService.getAll().forEach(IO::println);
    }

    /// Prints a numbered section header followed by a dashed underline.
    ///
    /// @param number Section number shown in brackets.
    /// @param title  Section title.
    private static void printHeader(String number, String title) {
        IO.println("\n[" + number + "] " + title);
        IO.println("----------------------------------------");
    }
}