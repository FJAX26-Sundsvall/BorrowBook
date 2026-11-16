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
        repository.save(user);
    
        // Assert
        assertEquals(user, repository.findById(id).get());
    
    }

    @Test
    public void shouldGetUserById() {
        // Arrange
        UserRepository repository = new InMemoryUserRepository();
        UUID id = repository.generateRandomId();
        User user = new User(id,"test", "gemäjl.com", UserRole.MEMBER);
        repository.save(user);

        // Act
        User getUser = repository.findById(id).get();

        // Assert
        assertEquals(user, getUser);

    }

      
}
