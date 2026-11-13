package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.AttributeDefinition;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/// Service layer for managing [Equipment]: creation with category-based attribute validation,
/// lookup, search, sorting and lifecycle status transitions.
///
/// All persistence goes through an [EquipmentRepository]; category rules are resolved via [CategoryService].
public class EquipmentService {

    private final EquipmentRepository repository;
    private final CategoryService categoryService;

    /// Creates a new service backed by the given repository and category service.
    ///
    /// @param repository      Storage for equipment.
    /// @param categoryService Used to resolve categories and their allowed attributes.
    public EquipmentService(EquipmentRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    /// Creates and persists a new Equipment instance after validating its attributes against the category rules.
    ///
    /// The validation process runs in three steps:
    /// 1. Verifies that the category exists via CategoryService.
    /// 2. Rejects any unpermitted attributes not defined in the category's allowed attributes.
    /// 3. Ensures all required attributes are present and that all provided values match their expected data types.
    ///
    /// @param name         Name of the equipment (e.g., "Snowshovel Automatical 3000").
    /// @param description  Free-text description providing details about condition, usage, or extra context.
    /// @param categoryId   ID of the target category governing the allowed attributes.
    /// @param manufacturer Brand or manufacturer name (e.g., "Makita", "Salomon"). Optional / can be null.
    /// @param supplier     Retailer or point of purchase (e.g., "Biltema", "Ahlsell"). Optional / can be null.
    /// @param attributes   Key-value map holding concrete attribute values (e.g., `{"length_cm": 180, "size": 43}`).
    ///                   Can be empty or null if the category has no required attributes.
    /// @return The saved Equipment instance with a generated unique ID.
    /// @throws IllegalArgumentException if the category is not found, if unknown attributes are supplied,
    ///                                  if a required attribute is missing, or if an attribute value has the wrong type.
    public Equipment createEquipment(String name, String description, String categoryId, String manufacturer, String supplier, Map<String, Object> attributes) {
        Category category = categoryService.getCategoryById(categoryId);
        Map<String, Object> inputAttributes = attributes != null ? attributes : Map.of();
        Map<String, AttributeDefinition> allowedDefinitions = category.allowedAttributes().stream()
                .collect(Collectors.toMap(AttributeDefinition::name, def -> def));

        for (String key : inputAttributes.keySet()) {
            if (!allowedDefinitions.containsKey(key)) {
                throw new IllegalArgumentException("Illegal attribute: " + key + " on Category: " + category.id());
            }
        }

        for (AttributeDefinition def : category.allowedAttributes()) {
            Object value = inputAttributes.get(def.name());

            if (def.required() && value == null) {
                throw new IllegalArgumentException("Missing required attribute: " + def.name() + " on Category: " + category.id());
            }

            if (value != null && !def.type().isInstance(value)) {
                throw new IllegalArgumentException("Attribute " + def.name() + " Must be of type " + def.type().getSimpleName());
            }
        }

        Equipment equipment = new Equipment(repository.generateRandomId(), name, description, categoryId, manufacturer, supplier, inputAttributes);
        repository.saveEquipment(equipment);
        return equipment;
    }

    /// Returns all equipment currently stored in the repository.
    ///
    /// @return List of all equipment, in repository order.
    public List<Equipment> getAll() {
        return repository.getAll();
    }

    /// Finds equipment whose manufacturer contains the given text (case-insensitive).
    ///
    /// Equipment without a manufacturer is excluded from the result.
    ///
    /// @param manufacturer Partial or full manufacturer name to search for.
    /// @return List of matching equipment; empty if nothing matches.
    /// @throws IllegalArgumentException if manufacturer is null or blank.
    public List<Equipment> getEquipmentByManufacturer(String manufacturer) {
        if (manufacturer == null || manufacturer.isBlank()) {
            throw new IllegalArgumentException("Manufacturer cannot be null or blank");
        }

        List<Equipment> equipment = getAll();

        return equipment.stream()
                .filter(e -> e.getManufacturer() != null
                        && e.getManufacturer().toLowerCase(Locale.ROOT)
                        .contains(manufacturer.toLowerCase(Locale.ROOT)))
                .toList();
    }

    /// Looks up a single piece of equipment by its ID.
    ///
    /// @param id Unique identifier of the equipment.
    /// @return The matching equipment, or `null` if the repository has no entry for the ID.
    /// @throws IllegalArgumentException if id is null.
    public Optional<Equipment> findEquipmentById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        return repository.getEquipmentById(id);
    }

    public Equipment getEquipmentById(UUID id) {
        return findEquipmentById(id).orElse(null);
    }

    /// Finds equipment whose name contains the given text (case-insensitive).
    ///
    /// @param name Partial or full equipment name to search for.
    /// @return List of matching equipment; empty if nothing matches.
    /// @throws IllegalArgumentException if name is null or blank.
    public List<Equipment> getEquipmentByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }

        return getAll().stream()
                .filter(e -> e.getName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    /// Permanent Removal of Equipment
    ///
    /// @param id UUID of Equipment to Remove
    /// @implNote Remember to call Method in [UserService#removeFavoriteFromAllUsers(UUID, User)] when using this method.
    public void removeEquipment(UUID id) {
        repository.removeEquipment(id);
    }

    /// Marks the specified equipment as under maintenance (e.g. for inspection, repair, or cleaning).
    ///
    /// @param id Unique identifier of the target equipment.
    /// @throws IllegalArgumentException if id is null.
    /// @throws IllegalStateException    if the equipment is retired.
    public void markUnderMaintenance(UUID id) {
        updateStatus(id, EquipmentStatus.MAINTENANCE);
    }

    /// Restores the specified equipment to available status, allowing it to be booked again.
    ///
    /// @param id Unique identifier of the target equipment.
    /// @throws IllegalArgumentException if id is null.
    /// @throws IllegalStateException    if the equipment is retired.
    public void markAsAvailable(UUID id) {
        updateStatus(id, EquipmentStatus.AVAILABLE);
    }

    /// Marks the specified equipment as booked.
    ///
    /// @param id Unique identifier of the target equipment.
    /// @throws IllegalArgumentException if id is null.
    /// @throws IllegalStateException    if the equipment is not currently `AVAILABLE`.
    public void markAsBooked(UUID id) {
        updateStatus(id, EquipmentStatus.BOOKED);
    }

    /// Permanently retires the specified equipment from service.
    ///
    /// @param id Unique identifier of the target equipment.
    /// @throws IllegalArgumentException if id is null.
    public void retireEquipment(UUID id) {
        updateStatus(id, EquipmentStatus.RETIRED);
    }

    /// Internal helper method handling status updates and state transition validations.
    ///
    /// Ensures business invariants:
    /// - Retired resources cannot be modified.
    /// - Optional transition guards can be added here centrally without duplicating code.
    ///
    /// @param id        Unique identifier of the target equipment.
    /// @param newStatus The target status to apply.
    /// @throws IllegalArgumentException if id is invalid or newStatus is null.
    /// @throws IllegalStateException    if attempting an invalid state transition.
    private void updateStatus(UUID id, EquipmentStatus newStatus) {
        Objects.requireNonNull(newStatus, "New status cannot be null");

        Equipment equipment = getEquipmentById(id);
        EquipmentStatus currentStatus = equipment.getStatus();

        if (currentStatus == EquipmentStatus.RETIRED && newStatus != EquipmentStatus.RETIRED) {
            throw new IllegalStateException("Cannot change status on retired product");
        }

        if (newStatus == EquipmentStatus.BOOKED && currentStatus != EquipmentStatus.AVAILABLE) {
            throw new IllegalStateException("Cannot only book equipment with available status");
        }

        equipment.setStatus(newStatus);
        repository.saveEquipment(equipment);
    }

    /// Finds equipment whose category ID contains the given text (case-insensitive).
    ///
    /// @param categoryString Partial or full category ID to search for (e.g. `"SPORT"`).
    /// @return List of matching equipment; empty if nothing matches.
    /// @throws IllegalArgumentException if categoryString is null or blank.
    public List<Equipment> getEquipmentByCategory(String categoryString) {
        if (categoryString == null || categoryString.isBlank()) {
            throw new IllegalArgumentException("Category string cannot be null or blank");
        }
        return getAll().stream()
                .filter(equipment -> equipment.getCategory().toLowerCase(Locale.ROOT)
                        .contains(categoryString.toLowerCase(Locale.ROOT)))
                .toList();
    }

    /// Returns all equipment matching an arbitrary predicate.
    ///
    /// Intended as a general-purpose building block for composed filters,
    /// see [#searchEquipmentWithSeveralFilters(String, String)].
    ///
    /// @param filter Predicate each piece of equipment must satisfy.
    /// @return List of equipment accepted by the filter; empty if none match.
    /// @throws NullPointerException if filter is null.
    public List<Equipment> searchEquipment(Predicate<Equipment> filter) {
        Objects.requireNonNull(filter, "Filter cannot be null");

        return getAll().stream()
                .filter(filter)
                .toList();
    }

    /// Searches equipment by name and category at the same time.
    ///
    /// Both criteria are case-insensitive `contains` matches and are combined with AND.
    /// A null or blank argument disables that criterion, so passing both as null returns everything.
    ///
    /// @param nameString     Partial name to match, or null/blank to ignore.
    /// @param categoryString Partial category ID to match, or null/blank to ignore.
    /// @return List of equipment satisfying all active criteria.
    public List<Equipment> searchEquipmentWithSeveralFilters(String nameString, String categoryString) {
        Predicate<Equipment> nameFilter =
                equipment -> nameString == null
                        || nameString.isBlank()
                        || equipment.getName().toLowerCase(Locale.ROOT)
                        .contains(nameString.toLowerCase(Locale.ROOT));

        Predicate<Equipment> categoryFilter =
                equipment -> categoryString == null
                        || categoryString.isBlank()
                        || equipment.getCategory().toLowerCase(Locale.ROOT)
                        .contains(categoryString.toLowerCase(Locale.ROOT));

        return searchEquipment(nameFilter.and(categoryFilter));
    }

    /// Returns a new, mutable list of all equipment sorted with the given comparator.
    ///
    /// @param comparator Ordering to apply.
    /// @return Sorted copy of all equipment.
    private List<Equipment> getSortedEquipment(Comparator<Equipment> comparator) {
        List<Equipment> eq = new ArrayList<>(repository.getAll());
        eq.sort(comparator);
        return eq;
    }

    /// Returns all equipment sorted alphabetically by name.
    ///
    /// @return Sorted list of equipment.
    public List<Equipment> getEquipmentSortedByName() {
        return getSortedEquipment(Comparator.comparing(Equipment::getName));
    }

    /// Returns all equipment sorted alphabetically by category ID.
    ///
    /// @return Sorted list of equipment.
    public List<Equipment> getEquipmentSortedByCategory() {
        return getSortedEquipment(Comparator.comparing(Equipment::getCategory));
    }

    /// Returns all equipment sorted by category ID, then by name within each category.
    ///
    /// @return Sorted list of equipment.
    public List<Equipment> getEquipmentSortedByCategoryAndName() {
        return getSortedEquipment(Comparator.comparing(Equipment::getCategory).thenComparing(Equipment::getName));

    }

    /// Returns all equipment sorted alphabetically by manufacturer.
    ///
    /// Equipment with the placeholder manufacturer `"Unknown"` is placed last.
    ///
    /// @return Sorted list of equipment.
    public List<Equipment> getEquipmentSortedByManufacturer() {
        return getSortedEquipment(Comparator.comparing(
                (Equipment e) -> e.getManufacturer().equals("Unknown")
        ).thenComparing(Equipment::getManufacturer));
    }
}
