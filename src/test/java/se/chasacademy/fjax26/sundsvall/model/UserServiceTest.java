package se.chasacademy.fjax26.sundsvall.model;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.lang.reflect.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserServiceTest {

    @Test
    public void shouldCreateLeader() {
        // Arrange
        UserRepository repo = new InMemoryUserRepository();
        UserService userService = new UserService(repo);

        // Act
        userService.createUser("Testo", "gemälj.com");


        // Assert
        //assertEquals(1, repo.getUserById())
    }

}
