package se.chasacademy.fjax26.sundsvall.model;

import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum EquipmentSearchFields {
    ID(equipment -> equipment.getId().toString()),
    NAME(Equipment::getName),
    DESCRIPTION(Equipment::getDescription),
    STATUS(equipment -> equipment.getStatus().toString()),
    CATEGORY(Equipment::getCategory),
    MANUFACTURER(Equipment::getManufacturer),
    SUPPLIER(Equipment::getSupplier),
    ATTRIBUTES(equipment -> equipment.getAttributes().values().stream()
            .map(String::valueOf)
            .collect(Collectors.joining(" ")));

    private final Function<Equipment, String> fieldValue;

    EquipmentSearchFields(Function<Equipment, String> fieldValue) {
        this.fieldValue = fieldValue;
    }

    public boolean matches(Equipment equipment, String term) {
        String value = fieldValue.apply(equipment);
        return value != null && value.toLowerCase(Locale.ROOT)
                .contains(term.toLowerCase(Locale.ROOT));
    }
}
