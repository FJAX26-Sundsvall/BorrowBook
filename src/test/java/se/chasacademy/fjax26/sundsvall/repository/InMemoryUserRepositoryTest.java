package se.chasacademy.fjax26.sundsvall.repository;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryUserRepositoryTest {
    @Test
    public void shouldSaveUserInRepository() {
        // Arrange
        UserRepository repository = new InMemoryUserRepository();
        UUID id = repository.generateRandomId();
        User user = new User(id,"test", "gemäjl.com", UserRole.MEMBER);

        // Act
        repository.saveUser(user);
    
        // Assert
        assertEquals(user, repository.getUserById(id));
    
    }

    @Test
    public void shouldGetUserById() {
        // Arrange
        UserRepository repository = new InMemoryUserRepository();
        UUID id = repository.generateRandomId();
        User user = new User(id,"test", "gemäjl.com", UserRole.MEMBER);
        repository.saveUser(user);

        // Act
        User getUser = repository.getUserById(id);

        // Assert
        assertEquals(user, getUser);

    }

      
}
