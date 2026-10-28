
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

public class ActivityService {

    private final ActivityRepository repository;
    private final AtomicLong activityCounter = new AtomicLong(0);

    public ActivityService(ActivityRepository repository) {
        this.repository = repository;
    }

    public Activity logActivity(ActivityType type, String description) {
        Activity activity = new Activity(
                activityCounter.incrementAndGet(),
                type,
                description,
                LocalDateTime.now()
        );

        return repository.save(activity);
    }

    private List<Activity> getLatestActivities() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingLong(Activity::id).reversed())
                .toList();
    }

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

    public List<String> getFormattedActivitiesForAdmin(User user) {
        if (user == null || user.getRole() != UserRole.ADMIN) {
            throw new SecurityException(
                    "Only administrators can view the activity history."
            );
        }

        return getFormattedActivities();
    }
}
