package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;

import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;

public final class EquipmentPredicates {

    private EquipmentPredicates() {
    }

    public static Predicate<Equipment> warrantyExpired(LocalDate referenceDate) {
        return e -> e.isWarrantyExpired(referenceDate);
    }

    public static Predicate<Equipment> isActiveInService() {
        return e -> e.status()!= EquipmentStatus.DECOMMISSIONED && e.status() != EquipmentStatus.RETIRED;
    }

    public static Predicate<Equipment> categoryContains(String query) {
        return contains(Equipment::getCategory, query);
    }

    private static Predicate<Equipment> contains(Function<Equipment, String> field, String query) {
        return e -> containsIgnoreCase(field.apply(e), query);
    }

    public static Predicate<Equipment> nameContains(String query) {
        return contains(Equipment::getName, query);
    }

    public static Predicate<Equipment> manufacturerContains(String query) {
        return contains(Equipment::getManufacturer, query);
    }

    public static Predicate<Equipment> nameFilter(String name){
        return matchAllIfBlank(name, nameContains(name));
    }

    public static Predicate<Equipment> categoryFilter(String category){
        return matchAllIfBlank(category, categoryContains(category));
    }

    private static Predicate<Equipment> matchAllIfBlank(String query, Predicate<Equipment> predicate) {
        if (query == null || query.isBlank()) {
            return e -> true;
        }
        return predicate;
    }

    private static boolean containsIgnoreCase(String text, String query) {
        if (text == null || query == null) {
            return false;
        }
        return text.toLowerCase(Locale.ROOT)
                .contains(query.toLowerCase(Locale.ROOT));
    }
}