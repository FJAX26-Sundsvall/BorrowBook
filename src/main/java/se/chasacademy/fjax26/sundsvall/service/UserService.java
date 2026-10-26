package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserService {

    UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public void createUser(String name, String contactInfo, UserRole role) {
        repository.saveUser(new User(repository.generateRandomId(), name, contactInfo, role));
    }

    public List<User> getAll() {
        return List.copyOf(repository.getAll());
    }

    public void removeUser(UUID id) {
        repository.removeUser(id);
    }

    public List<User> getUsersByName(String name) {
        List<User> users = getAll();

        return users.stream()
                .filter(user -> user.getName().equals(name))
                .toList();
    }
    public Optional<User> getUserById(UUID id) {
            return repository.getAll().stream()
                    .filter(user -> user.getId().equals(id))
                    .findFirst();
        }
}
