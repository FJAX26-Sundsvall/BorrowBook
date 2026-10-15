package se.chasacademy.fjax26.sundsvall.model;

import se.chasacademy.fjax26.sundsvall.service.CategoryService;

import java.util.UUID;

public class Equipment {
    private final UUID id;
    private final String name;
    private final String description;
    private boolean available;
    private final String category;

    public Equipment(UUID id, String name, String description, String category, CategoryService categoryService) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.available = true;
        String preFetch = categoryService.getCategory(category);
        if (preFetch != null) {
            this.category = category;
        } else {
            this.category = "Ingen";
        }
    }

    @Override
    public String toString() {
        return String.format("Material: %s\n\tBeskrivning: %s\n\tTillgänglig: %s\n\tKategori: %s",
                name,
                description,
                available ? "Tillgänlig" : "Ej tillgänglig",
                category);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
