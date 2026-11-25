package se.chasacademy.fjax26.sundsvall.repository.json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;

import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JsonUserRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void savedUserWithFavoritesShouldReloadUnchangedInNewRepositoryInstance() {
        // Arrange
        Path jsonFile = tempDir.resolve("users-test.json");
        JsonUserRepository repository = new JsonUserRepository(jsonFile);
        UUID favoriteId = UUID.randomUUID();
        User user = new User(
                UUID.randomUUID(),
                "Kalle",
                "kalle@mail.com",
                UserRole.MEMBER,
                Set.of(favoriteId)
        );
        repository.save(user);

        // Act
        JsonUserRepository reloadedRepository = new JsonUserRepository(jsonFile);
        User reloaded = reloadedRepository.findById(user.getId()).orElseThrow();

        // Assert
        assertEquals(user, reloaded);
        assertEquals(Set.of(favoriteId), reloaded.getEquipmentFavorites());
        assertEquals(UserRole.MEMBER, reloaded.getRole());
    }
}