package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Activity;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class InMemoryActivityRepository implements ActivityRepository {

    private final List<Activity> activities = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();


    @Override
    public Activity save(Activity activity) {
        lock.lock();
        try {
            activities.add(activity);
            return activity;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Activity> findAll() {
        lock.lock();
        try {
            return List.copyOf(activities);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<Activity> findById(Long id) {
        lock.lock();
        try {
            return activities.stream()
                .filter(activity -> activity.id() == id)
                .findFirst();
        } finally {
            lock.unlock();
        }
    }
}
