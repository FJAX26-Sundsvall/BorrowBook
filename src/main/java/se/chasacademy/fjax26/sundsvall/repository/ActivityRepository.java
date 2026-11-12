package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Activity;

import java.util.List;
import java.util.Optional;

/// Storage contract for [Activity] audit entries.
public interface ActivityRepository {

    /// Stores an activity.
    ///
    /// @param activity Activity to store.
    /// @return The stored activity.
    Activity save(Activity activity);

    /// Returns all stored activities.
    ///
    /// @return All activities, in insertion order.
    List<Activity> findAll();

    /// Looks up an activity by its sequential ID.
    ///
    /// @param id Activity ID.
    /// @return The matching activity, or empty if none exists.
    Optional<Activity> findById(long id);
}
