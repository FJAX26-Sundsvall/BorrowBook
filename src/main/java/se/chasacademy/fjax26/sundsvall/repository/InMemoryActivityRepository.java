package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Activity;

import java.util.*;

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
    public Optional <Activity> findById(UUID id) {
        return activities.stream()
                .filter(activity -> activity.id().equals(id))
                .findFirst();
    }
}
