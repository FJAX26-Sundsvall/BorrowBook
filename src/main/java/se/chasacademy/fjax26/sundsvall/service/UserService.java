package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.List;
import java.util.UUID;

public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public void createUser(String name, String contactInfo, UserRole role) {
        repository.saveUser(new User(repository.generateRandomId(), name, contactInfo, role));
    }

    public List<User> getAll() {
        return List.copyOf(repository.getAll());
    }

    public List<User> getByName(String name) {
        List<User> users = getAll();

        return users.stream()
                .filter(e -> e.getName().equalsIgnoreCase(name))
                .toList();
    }
    public void removeUser(UUID id) {
        repository.removeUser(id);
    }
}
