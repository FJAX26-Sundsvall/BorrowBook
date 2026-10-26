
package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Activity;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.ActivityRepository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class ActivityService {

    private final ActivityRepository repository;

    public ActivityService(ActivityRepository repository) {
        this.repository = repository;
    }

    public Activity logActivity(String type, String description) {
        Activity activity = new Activity(
                UUID.randomUUID(),
                type,
                description,
                LocalDateTime.now()
        );

        return repository.save(activity);
    }

    private List<Activity> getAllActivities() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Activity::timestamp))
                .toList();
    }

    private List<Activity> getLatestActivities() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Activity::timestamp).reversed())
                .toList();
    }

    private List<String> getFormattedActivities() {
        return getLatestActivities().stream()
                .map(activity -> {
                    String eventName = switch (activity.type()) {
                        case "BOOKING_CREATED" -> "Bokning skapades";
                        case "BOOKING_CANCELED" -> "Bokning avbröts";
                        case "BOOKING_RETURNED" -> "Bokning återlämnades";
                        default -> activity.type();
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
                    "Endast administratörer får visa aktivitetshistoriken."
            );
        }

        return getFormattedActivities();
    }


}
