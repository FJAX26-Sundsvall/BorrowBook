package se.chasacademy.fjax26.sundsvall.repository.json;

import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JsonUserRepository extends AbstractJsonRepository<User, UUID> implements UserRepository {

    public JsonUserRepository(Path path) {
        super(path, User.class, User::getId);
    }

    @Override
    public Optional<User> findUserByEmail(String email) {
        return data.values().stream()
                .filter(user -> user.getContactInfo().equalsIgnoreCase(email.trim()))
                .findFirst();
    }
}
