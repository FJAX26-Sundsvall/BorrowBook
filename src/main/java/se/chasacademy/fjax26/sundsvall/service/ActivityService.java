
package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.exceptions.UnauthorizedAccessException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.ActivityRepository;

import java.time.LocalDateTime;
import java.util.*;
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

    public List<String> getFormattedActivities(User performedBy) {
        Objects.requireNonNull(performedBy, "User cannot be null");

        requireViewLogPermission(performedBy, "Attempt at viewing restricted activity history");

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


    private void requireViewLogPermission(User performedBy, String actionDescription) {
        if (!performedBy.getRole().hasPermission(Permission.VIEW_REPORTS_AND_LOGS)) {
            logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, actionDescription);
            throw new UnauthorizedAccessException("Unauthorized " + actionDescription.toLowerCase(Locale.ROOT));
        }
    }

}