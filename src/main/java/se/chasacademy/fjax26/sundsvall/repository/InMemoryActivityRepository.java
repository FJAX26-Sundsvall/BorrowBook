package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Activity;
import java.util.*;

/// [ActivityRepository] backed by an in-memory `ArrayList`. Not thread-safe; data is lost when the JVM exits.
public class InMemoryActivityRepository implements ActivityRepository {

    private final List<Activity> activities = new ArrayList<>();

    @Override
    public Activity save(Activity activity) {
        activities.add(activity);
        return activity;
    }

    @Override
    public List<Activity> findAll() {
        return List.copyOf(activities);
    }

    @Override
    public Optional<Activity> findById(long id) {
        return activities.stream()
                .filter(activity -> activity.id() == id)
                .findFirst();
    }
}
