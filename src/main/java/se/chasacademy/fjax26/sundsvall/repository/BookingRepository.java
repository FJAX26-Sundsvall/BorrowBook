package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Booking;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/// Storage contract for [Booking]s, including the queries needed by booking rules and user views.
///
/// "Active" in this interface means [se.chasacademy.fjax26.sundsvall.model.BookingStatus#isActive()] returns `true`.
public interface BookingRepository {
    /// Stores a booking. Saving a booking whose ID already exists replaces the previous version.
    ///
    /// @param booking Booking to store.
    /// @return The stored booking.
    Booking save(Booking booking);

    /// Looks up a booking by ID.
    ///
    /// @param id Booking ID.
    /// @return The matching booking, or empty if none exists.
    Optional<Booking> findById(UUID id);

    /// Returns all bookings regardless of status.
    ///
    /// @return All bookings.
    List<Booking> findAll();

    /// Checks whether a booking with the given ID exists.
    ///
    /// @param id Booking ID.
    /// @return `true` if a booking exists.
    boolean existsById(UUID id);

    /// Deletes the booking with the given ID.
    ///
    /// @param id Booking ID.
    /// @return `true` if a booking was removed, `false` if none existed.
    boolean deleteById(UUID id);

    /// Counts the customer's active bookings. Used to enforce the per-role booking limit.
    ///
    /// @param customerId ID of the user.
    /// @return Number of active bookings for that user.
    int countActiveBookingsByCustomerId(UUID customerId);

    /// Returns all bookings made by a customer, any status.
    ///
    /// @param customerId ID of the user.
    /// @return The user's bookings.
    List<Booking> findByCustomerId(UUID customerId);

    /// Returns all active bookings across all customers.
    ///
    /// @return Active bookings.
    List<Booking> findAllActive();

    /// Returns a customer's active bookings.
    ///
    /// @param customerId ID of the user.
    /// @return The user's active bookings.
    List<Booking> findActiveByCustomerId(UUID customerId);

    /// Generates a new random ID for a booking.
    ///
    /// @return A fresh random UUID.
    default UUID generateRandomId() {
        return UUID.randomUUID();
    }
    Optional<Booking> findActiveById(UUID id);
}
