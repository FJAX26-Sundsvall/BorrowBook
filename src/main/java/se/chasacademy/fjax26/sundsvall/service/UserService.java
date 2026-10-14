package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Leader;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.UUID;

public class UserService {

    UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public void createUser(String name, String contactInfo) {
        repository.saveUser(new Leader(repository.generateRandomId(), name, contactInfo));
    }
}
