
package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Activity;
import se.chasacademy.fjax26.sundsvall.model.ActivityType;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.ActivityRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

public class ActivityService {

    private final ActivityRepository repository;
    private final AtomicLong activityCounter = new AtomicLong(0);

    public ActivityService(ActivityRepository repository) {
        this.repository = repository;
    }

    public Activity logActivity(UUID userId, ActivityType type, String description) {
        Activity activity = new Activity(
                activityCounter.incrementAndGet(),
                userId,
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

    public List<String> getFormattedActivities(User user) {
        Objects.requireNonNull(user, "User cannot be null");

        if (user.getRole() != UserRole.ADMIN) {
            logActivity(user.getId(), ActivityType.UNAUTHORIZED_ACCESS, "Attempt to view restricted activity history");
            throw new SecurityException(
                    "Only administrators can view the activity history."
            );
        }

        return getLatestActivities().stream()
                .map(activity -> String.format(
                        "[%s] | %-25s | By User: %s | %s",
                        activity.timestamp(),
                        activity.type(),
                        activity.userId(),
                        activity.description()
                        ))
                .toList();
    }


}
