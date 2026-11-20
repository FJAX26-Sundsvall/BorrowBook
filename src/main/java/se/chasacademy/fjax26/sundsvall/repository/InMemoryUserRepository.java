package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID, User> users = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();


    @Override
    public Optional<User> findById(UUID id) {
        lock.lock();
        try {
            return Optional.ofNullable(users.get(id));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<User> findAll() {
        lock.lock();
        try {
            return List.copyOf(users.values());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public User save(User user) {
        lock.lock();
        try {
            users.put(user.getId(), user);
        } finally {
            lock.unlock();
        }
        return user;
    }

    @Override
    public Optional<User> findUserByEmail(String email) {
        if (email == null || email.isBlank() || !email.trim().contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }

        lock.lock();
        try {
            return users.values().stream()
                    .filter(user -> user.getContactInfo() != null)
                    .filter(user -> Arrays.stream(user.getContactInfo().split(","))
                            .map(String::trim)
                            .filter(contact -> contact.contains("@"))
                            .anyMatch(contact -> contact.equalsIgnoreCase(email.trim())))
                    .findFirst();
        } finally {
            lock.unlock();
        }
    }

}
