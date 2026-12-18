package se.chasacademy.fjax26.sundsvall.repository.postgres;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class PostgresUserRepository implements UserRepository {
    private final JdbcClient jdbc;

    public PostgresUserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<User> findUserByEmail(String email) {
        // behåll samma validering som InMemoryUserRepository har, så testerna beter sig likadant
        return jdbc.sql("SELECT id, name, contact_info, role FROM users WHERE contact_info = :email")
                .param("email", email)
                .query(this::mapUser)
                .optional();
    }

    @Override
    public List<User> findAll() {
        return jdbc.sql("SELECT id, name, contact_info, role FROM users")
                .query(this::mapUser)
                .list();
    }

    @Override
    @Transactional
    public User save(User user) {
        // 1. Ny användare → INSERT. Finns id:t redan → UPDATE istället (en "upsert")
        jdbc.sql("""
            INSERT INTO users (id, name, contact_info, role)
            VALUES (:id, :name, :contactInfo, :role)
            ON CONFLICT (id) DO UPDATE
            SET name         = EXCLUDED.name,
                contact_info = EXCLUDED.contact_info,
                role         = EXCLUDED.role
            """)
                .param("id", user.id())
                .param("name", user.name())
                .param("contactInfo", user.contactInfo())
                .param("role", user.role().name())      // "MEMBER", inte "Member"
                .update();

        // 2. Favoriterna: töm och skriv om, så matchar tabellen exakt det Set som finns i User
        jdbc.sql("DELETE FROM user_favorites WHERE user_id = :userId")
                .param("userId", user.id())
                .update();

        for (UUID equipmentId : user.equipmentFavorites()) {
            jdbc.sql("INSERT INTO user_favorites (user_id, equipment_id) VALUES (:userId, :equipmentId)")
                    .param("userId", user.id())
                    .param("equipmentId", equipmentId)
                    .update();
        }

        return user;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jdbc.sql("""
                        
                            SELECT id, name, contact_info, role
                        FROM users
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(this::mapUser)
                .optional();
    }

    // Gör om en rad i ResultSet till en User-record
    private User mapUser(ResultSet rs, int rowNum) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        return new User(
                id,
                rs.getString("name"),
                rs.getString("contact_info"),
                UserRole.valueOf(rs.getString("role")),
                findFavorites(id)
        );
    }

    private Set<UUID> findFavorites(UUID userId) {
        return jdbc.sql("SELECT equipment_id FROM user_favorites WHERE user_id = :userId")
                .param("userId", userId)
                .query(UUID.class)
                .set();
    }
}
