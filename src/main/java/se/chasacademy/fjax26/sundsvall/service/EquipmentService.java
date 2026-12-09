package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentNotFoundException;
import se.chasacademy.fjax26.sundsvall.exceptions.UnauthorizedAccessException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class EquipmentService {

    private final EquipmentRepository repository;
    private final CategoryService categoryService;
    private final ActivityService activityService;

    public EquipmentService(EquipmentRepository repository, CategoryService categoryService, ActivityService activityService) {
        this.repository = repository;
        this.categoryService = categoryService;
        this.activityService = activityService;
    }

    /// Creates and persists a new Equipment instance after validating its attributes against the category rules.
    ///
    /// The validation process runs in three steps:
    /// 1. Verifies that the category exists via CategoryService.
    /// 2. Rejects any unpermitted attributes not defined in the category's allowed attributes.
    /// 3. Ensures all required attributes are present and that all provided values match their expected data types.
    ///
    /// @param name                   Name of the equipment (e.g., "Snowshovel Automatical 3000").
    /// @param description            Free-text description providing details about condition, usage, or extra context.
    /// @param categoryId             ID of the target category governing the allowed attributes.
    /// @param manufacturer           Brand or manufacturer name (e.g., "Makita", "Salomon"). Optional / can be null.
    /// @param supplier               Retailer or point of purchase (e.g., "Biltema", "Ahlsell"). Optional / can be null.
    /// @param attributes             Key-value map holding concrete attribute values (e.g., `{"length_cm": 180, "size": 43}`).
    ///                   Can be empty or null if the category has no required attributes.
    /// @param purchaseDate
    /// @param warrantyDurationMonths
    /// @return The saved Equipment instance with a generated unique ID.
    /// @throws IllegalArgumentException if the category is not found, if unknown attributes are supplied,
    ///                                  if a required attribute is missing, or if an attribute value has the wrong type.

    public Equipment createEquipment(User performedBy, String name, String description, String categoryId, String manufacturer, String supplier, Map<String, Object> attributes, LocalDate purchaseDate, int warrantyDurationMonths) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        requireEquipmentPermission(performedBy, "Attempt at creating equipment");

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

        Equipment equipment = new Equipment(repository.generateRandomId(), name, description, categoryId, manufacturer, supplier, inputAttributes, purchaseDate, warrantyDurationMonths);
        repository.save(equipment);
        activityService.logActivity(performedBy.getId(),ActivityType.EQUIPMENT_CREATED, "Equipment successfully created");
        return equipment;
    }

    public List<Equipment> getAll() {
        return List.copyOf(repository.findAll());
    }

    public List<Equipment> getEquipmentByManufacturer(String manufacturer) {
        if (manufacturer == null || manufacturer.isBlank()) {
            throw new IllegalArgumentException("Manufacturer cannot be null or blank");
        }
        return List.copyOf(searchEquipment(EquipmentPredicates.manufacturerContains(manufacturer)));
    }

    public Equipment getEquipmentById(UUID id) {
        Objects.requireNonNull(id, "ID cannot be null");
        return repository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));
    }

    public List<Equipment> getEquipmentByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }

        return List.copyOf(searchEquipment(EquipmentPredicates.nameContains(name)));
    }

    /// Permanently removes a piece of equipment.
    ///
    /// Implementation note: call [UserService#removeFavoriteFromAllUsers(UUID, User)]
    /// as well, so that the removed equipment does not stay in any user's favorites.
    ///
    /// @param id UUID of the equipment to remove
    public void removeEquipment(User performedBy, UUID id) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        requireEquipmentPermission(performedBy, "Attempt at removing equipment");

        repository.deleteById(id);
        activityService.logActivity(performedBy.getId(), ActivityType.EQUIPMENT_REMOVED, "Equipment successfully removed");
    }

    /// Marks the specified equipment as under maintenance (e.g. for inspection, repair, or cleaning).
    public Equipment markUnderMaintenance(User performedBy, UUID id) {
        return updateStatus(performedBy, id, EquipmentStatus.MAINTENANCE);
    }

    /// Restores the specified equipment to available status, allowing it to be booked again.
    public Equipment markAsAvailable(User performedBy, UUID id) {
        return updateStatus(performedBy, id, EquipmentStatus.AVAILABLE);
    }

    /// Marks the specified equipment as booked.
    public Equipment markAsBooked(User performedBy, UUID id) {
        return updateStatus(performedBy, id, EquipmentStatus.BOOKED);
    }

    /// Permanently retires the specified equipment from service.
    public Equipment retireEquipment(User performedBy, UUID id) {
        return updateStatus(performedBy, id, EquipmentStatus.RETIRED);
    }

    public Equipment decommissionEquipment(User performedBy, UUID id) {
        return updateStatus(performedBy, id, EquipmentStatus.DECOMMISSIONED);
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
    private Equipment updateStatus(User performedBy, UUID id, EquipmentStatus newStatus) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");

        requireEquipmentPermission(performedBy, "Attempt at changing status on equipment");

        Objects.requireNonNull(newStatus, "New status cannot be null");

        Equipment equipment = getEquipmentById(id);
        EquipmentStatus currentStatus = equipment.getStatus();

        if (currentStatus == EquipmentStatus.RETIRED && newStatus != EquipmentStatus.RETIRED) {
            throw new IllegalStateException("Cannot change status on retired product");
        }

        if (currentStatus == EquipmentStatus.DECOMMISSIONED && newStatus != EquipmentStatus.DECOMMISSIONED) {
            throw new IllegalStateException("Cannot change status on decommissioned product");
        }

        if (newStatus == EquipmentStatus.BOOKED && currentStatus != EquipmentStatus.AVAILABLE) {
            throw new IllegalStateException("Cannot only book equipment with available status");
        }

        Equipment updatedEquipment = equipment.withStatus(newStatus);
        repository.save(updatedEquipment);
        activityService.logActivity(performedBy.getId(), ActivityType.EQUIPMENT_STATUS_CHANGED, "Equipment status changed to " + newStatus.name());

        return updatedEquipment;
    }

    // equipment with expired warranty
    public List<Equipment> getEquipmentWithExpiredWarranty() {
        return List.copyOf(getEquipmentWithExpiredWarranty(LocalDate.now()));
    }
    public List<Equipment> getEquipmentWithExpiredWarranty(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "Reference date cannot be null");
        return List.copyOf(searchEquipment(EquipmentPredicates.warrantyExpired(referenceDate)));
    }

    // equipment that needs to be decommissioned(warranty expired)
    public List<Equipment> getEquipmentRequiringDecommissioning() {
        return List.copyOf(getEquipmentRequiringDecommissioning(LocalDate.now()));
    }
    public List<Equipment> getEquipmentRequiringDecommissioning(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "Reference date cannot be null");
        Predicate<Equipment> filter = EquipmentPredicates.warrantyExpired(referenceDate)
                .and(EquipmentPredicates.isActiveInService());
        return List.copyOf(searchEquipment(filter));
    }

    public List<Equipment> getEquipmentByCategory(String categoryString) {
        if (categoryString == null || categoryString.isBlank()) {
            throw new IllegalArgumentException("Category string cannot be null or blank");
        }
        return List.copyOf(searchEquipment(EquipmentPredicates.categoryContains(categoryString)));
    }

    public List<Equipment> searchEquipment(Predicate<Equipment> filter) {
        Objects.requireNonNull(filter, "Filter cannot be null");

        return List.copyOf(getAll().stream()
                .filter(filter)
                .toList());
    }

    public List<Equipment> searchEquipmentWithSeveralFilters(String name, String category) {
        return List.copyOf(searchEquipment(EquipmentPredicates.nameFilter(name)
                .and(EquipmentPredicates.categoryFilter(category))));
    }

    private List<Equipment> getSortedEquipment(Comparator<Equipment> comparator) {
        List<Equipment> eq = new ArrayList<>(repository.findAll());
        eq.sort(comparator);
        return List.copyOf(eq);
    }

    public List<Equipment> getEquipmentSortedByName() {
        return List.copyOf(getSortedEquipment(EquipmentComparators.BY_NAME));
    }

    public List<Equipment> getEquipmentSortedByCategory() {
        return List.copyOf(getSortedEquipment(EquipmentComparators.BY_CATEGORY));
    }

    public List<Equipment> getEquipmentSortedByCategoryAndName() {
        return List.copyOf(getSortedEquipment(EquipmentComparators.BY_CATEGORY_THEN_NAME));

    }

    public List<Equipment> getEquipmentSortedByManufacturer() {
        return List.copyOf(getSortedEquipment(EquipmentComparators.BY_MANUFACTURER_UNKNOWN_LAST));
    }

    // PRIVATE HELPERS
    private void requireEquipmentPermission(User performedBy, String actionDescription) {
        if (!performedBy.getRole().hasPermission(Permission.MANAGE_EQUIPMENT)) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, actionDescription);
            throw new UnauthorizedAccessException("Unauthorized " + actionDescription.toLowerCase(Locale.ROOT));
        }
    }
}
