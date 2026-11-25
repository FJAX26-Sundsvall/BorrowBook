package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.Comparator;

public final class EquipmentComparators {

    private EquipmentComparators() {}

    public static final Comparator<Equipment> BY_NAME =
            Comparator.comparing(Equipment::getName);

    public static final Comparator<Equipment> BY_CATEGORY =
            Comparator.comparing(Equipment::getCategory);

    public static final Comparator<Equipment> BY_CATEGORY_THEN_NAME =
            BY_CATEGORY.thenComparing(BY_NAME);

    public static final Comparator<Equipment> BY_MANUFACTURER_UNKNOWN_LAST =
            Comparator.comparing((Equipment e) -> Equipment.UNKNOWN.equals(e.getManufacturer())).thenComparing(Equipment::getManufacturer);
}