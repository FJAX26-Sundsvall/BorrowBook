
package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Activity;
import se.chasacademy.fjax26.sundsvall.model.ActivityType;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.ActivityRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/// Audit log service. Records [Activity] events (booking created/canceled/returned)
/// and exposes a formatted history to administrators.
///
/// IDs are assigned from an in-memory counter, so they restart at 1 for each service instance.
public class ActivityService {

    private final ActivityRepository repository;
    private final AtomicLong activityCounter = new AtomicLong(0);

    /// Creates a new service backed by the given repository.
    ///
    /// @param repository Storage for activities.
    public ActivityService(ActivityRepository repository) {
        this.repository = repository;
    }

    /// Records a new activity with the next sequential ID and the current timestamp.
    ///
    /// @param type        Kind of event.
    /// @param description Free-text details, e.g. the affected booking ID.
    /// @return The saved activity.
    public Activity logActivity(ActivityType type, String description) {
        Activity activity = new Activity(
                activityCounter.incrementAndGet(),
                type,
                description,
                LocalDateTime.now()
        );

        return repository.save(activity);
    }

    /// Returns all activities, newest (highest ID) first.
    ///
    /// @return Activities sorted by ID descending.
    private List<Activity> getLatestActivities() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingLong(Activity::id).reversed())
                .toList();
    }

    /// Formats all activities, newest first, as `timestamp | event name | description`.
    ///
    /// @return One formatted line per activity.
    private List<String> getFormattedActivities() {
        return getLatestActivities().stream()
                .map(activity -> {
                    String eventName = switch (activity.type()) {
                        case BOOKING_CREATED -> "Booking created";
                        case BOOKING_CANCELED -> "Booking canceled";
                        case BOOKING_RETURNED -> "Booking returned";
                    };

                    return activity.timestamp()
                            + " | "
                            + eventName
                            + " | "
                            + activity.description();
                })
                .toList();
    }

    /// Returns the formatted activity history, restricted to administrators.
    ///
    /// @param user The requesting user; must have role `ADMIN`.
    /// @return One formatted line per activity, newest first.
    /// @throws SecurityException if user is null or is not an `ADMIN`.
    public List<String> getFormattedActivitiesForAdmin(User user) {
        if (user == null || user.getRole() != UserRole.ADMIN) {
            throw new SecurityException(
                    "Only administrators can view the activity history."
            );
        }

        return getFormattedActivities();
    }
}
