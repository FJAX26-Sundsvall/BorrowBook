package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;

public final class EquipmentPredicates {

    private EquipmentPredicates() {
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

    private static boolean containsIgnoreCase(String text, String query) {
        if (text == null || query == null) {
            return false;
        }
        return text.toLowerCase(Locale.ROOT)
                .contains(query.toLowerCase(Locale.ROOT));
    }
}