package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserRepositoryInterfaceTest {
    @Test
    public void NoneOfUUIDsShouldBeSameAfter10000Iterations() {
        // Arrange
        UserRepository repository = new InMemoryUserRepository();
        List<UUID> ids = new ArrayList<>();

        // Act
        for (int i = 100; i < 10000; i++) {
            ids.add(repository.generateRandomId());
        }

        boolean allUnique = true;
        for (UUID id : ids) {
            if (ids.stream().filter(id::equals).count() > 1) {
                allUnique = false;
                break;
            }
        }

        // Assert
        assertTrue(allUnique);
    }

}
