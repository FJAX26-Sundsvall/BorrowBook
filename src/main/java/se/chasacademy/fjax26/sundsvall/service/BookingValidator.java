package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.exceptions.*;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class BookingValidator {

    private final BookingRepository repository;
    private final List<BookingRule> rules;

    public BookingValidator(BookingRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository cannot be null");
        this.rules = createRules();
    }



    public void validateCreate(List<Equipment> equipments, User user, LocalDateTime bookingDate, LocalDateTime dueDate) {
        if (bookingDate.isAfter(dueDate)) {
            throw new InvalidBookingRequestException("Booking date cannot be after due date");
        }
        if (equipments.isEmpty()) {
            throw new InvalidBookingRequestException("Booking must include at least one equipment");
        }

        equipments.forEach(equipment -> rules.forEach(rule -> rule.ruleCheck(equipment, user)));

        Set<UUID> requestedEquipmentIds = equipments.stream()
                .map(Equipment::id)
                .collect(Collectors.toSet());

        if (hasOverlappingActiveBooking(requestedEquipmentIds, bookingDate, dueDate, null)) {
            throw new BookingConflictException("One or more selected equipment are already booked during requested period");
        }
    }

    public void validateExtend(Booking booking, LocalDateTime extendedDueDate) {
        if (!booking.status().isActive()) {
            throw new BookingConflictException("Cannot extend a booking that is not active");
        }

        LocalDateTime oldDueDate = booking.dueDate();
        if (!extendedDueDate.isAfter(oldDueDate)) {
            throw new InvalidBookingRequestException("Extended due date is not after current due date");
        }

        if (hasOverlappingActiveBooking(new HashSet<>(booking.itemIds()), booking.bookingDate(), extendedDueDate, booking.id())) {
            throw new BookingConflictException("Extended due date overlaps with an existing booking");
        }
    }

    public void validateCancel(Booking booking) {
        requireStatusNotIn(booking, EnumSet.of(BookingStatus.RETURNED, BookingStatus.BORROWED), "cancel");
    }

    public void validateReturn(Booking booking) {
        requireStatusNotIn(booking, EnumSet.of(BookingStatus.RETURNED, BookingStatus.CANCELED), "return");
    }

    public void validateBorrow(Booking booking) {
        if (booking.status() != BookingStatus.PENDING) {
            throw new InvalidBookingStateException(
                    "Cannot borrow a booking with status " + booking.status() + ", booking: " + booking.id());
        }
    }


    // ---------- HELPERS ----------

    private void requireStatusNotIn(Booking booking, Set<BookingStatus> forbidden, String action) {
        if (forbidden.contains(booking.status())) {
            throw new InvalidBookingStateException(
                    "Cannot " + action + " a booking with status " + booking.status() + ", booking: " + booking.id());
        }
    }

    private boolean hasOverlappingActiveBooking(Set<UUID> itemIds, LocalDateTime from, LocalDateTime to, UUID excludeBookingId) {
        return repository.findAllActive().stream()
                .filter(b -> !b.id().equals(excludeBookingId))
                .filter(b -> b.itemIds().stream().anyMatch(itemIds::contains))
                .anyMatch(b -> !b.bookingDate().isAfter(to) && !b.dueDate().isBefore(from));
    }

    private List<BookingRule> createRules() {
        return List.of(
                new BookingRule(
                        (equipment, _) -> equipment.isAvailable(),
                        (equipment, _) -> new EquipmentUnavailableException(equipment.getId())
                ),
                new BookingRule(
                        (_, user) -> repository.countActiveBookingsByCustomerId(user.getId())
                                < user.getRole().getMaxActiveBookings(),
                        (_, user) -> new BookingLimitExceededException(
                                user.getId(), user.getRole().getMaxActiveBookings())
                )
        );
    }
}
