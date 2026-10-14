package se.chasacademy.fjax26.sundsvall.model;

public class Equipment {
    private String name;
    private String description;
    private int id;
    private boolean available;
    private static int nextId;
    private EquipmentType equipmentType;

    public Equipment(String name, String description, EquipmentType equipmentType) {
        this.name = name;
        this.description = description;
        this.available = true;
        this.id = nextId++;
    }


}
