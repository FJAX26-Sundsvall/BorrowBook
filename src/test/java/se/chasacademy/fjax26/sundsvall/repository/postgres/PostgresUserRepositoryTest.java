package se.chasacademy.fjax26.sundsvall.repository.postgres;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PostgresUserRepositoryTest {

    private JdbcClient jdbc;
    private UserRepository repository;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:postgresql://localhost:5432/boilerroom_test",
                "fredrik",
                System.getenv("PGPASSWORD")        // lösenordet i koden hamnar i git
        );
        jdbc = JdbcClient.create(dataSource);
        repository = new PostgresUserRepository(jdbc);

        // Börja varje test med tomma tabeller
        jdbc.sql("TRUNCATE users CASCADE").update();
    }

    @Test
    void shouldFindUserById() {
        // Arrange – lägg in en rad direkt med SQL (save finns ju inte än)
        UUID id = UUID.randomUUID();
        jdbc.sql("""
                        INSERT INTO users (id, name, contact_info, role)
                        VALUES (:id, 'test', 'test@mejl.se', 'MEMBER')
                        """)
                .param("id", id)
                .update();

        // Act
        Optional<User> result = repository.findById(id);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("test", result.get().name());
        assertEquals(UserRole.MEMBER, result.get().role());
        assertTrue(result.get().equipmentFavorites().isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenUserDoesNotExist() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void shouldFindUserByEmail() {
        // Arrange: samma INSERT som ovan
        // Act + Assert: findUserByEmail("test@mejl.se") ska hitta användaren
    }
}