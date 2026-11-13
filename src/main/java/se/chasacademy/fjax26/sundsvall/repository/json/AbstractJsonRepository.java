package se.chasacademy.fjax26.sundsvall.repository.json;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/// Abstract base class for all JsonRepos
/// @param <T> eg., Category.class, Equipment.class
/// @param <ID> eg., ID of Category or Equipment


public abstract class AbstractJsonRepository<T, ID> {

    private final Path filePath;
    private final Class<T> saveClass;
    private final Function<T, ID> idExtractor;
    private final ObjectMapper mapper = JsonConfig.getMapper();
    protected final Map<ID, T> data = new ConcurrentHashMap<>();

    protected AbstractJsonRepository(Path filePath, Class<T> saveClass, Function<T, ID> idExtractor) {
        this.filePath = Objects.requireNonNull(filePath, "FilePath cannot be null");
        this.saveClass = Objects.requireNonNull(saveClass, "SaveClass cannot be null");
        this.idExtractor = Objects.requireNonNull(idExtractor, "IdExtractor cannot be null");
        initializeStorage();
    }

    private void initializeStorage() {
        try {
            if (filePath.getParent() != null && Files.notExists(filePath.getParent())) {
                Files.createDirectories(filePath.getParent());
            }

            if (Files.notExists(filePath)) {
                Files.createFile(filePath);
                saveToFile();
                return;
            }

            loadFromFile();

        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize storage", e);
        }
    }

    private void saveToFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE
        )) {
            mapper.writeValue(writer, data.values());
        } catch (IOException e) {
            throw new RuntimeException("Failed to write JSON data to: " + filePath, e);
        }
    }

    private void loadFromFile() {

        try {
            if (Files.size(filePath) == 0) {
                return;
            }

            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                CollectionType listType = mapper.getTypeFactory().constructCollectionType(List.class, saveClass);
                List<T> loadedData = mapper.readValue(reader, listType);

                data.clear();
                loadedData.forEach(d -> data.put(idExtractor.apply(d), d));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON data from: " + filePath, e);
        }
    }

    public T save(T entity) {
        Objects.requireNonNull(entity, "Entity cannot be null");

        ID id = idExtractor.apply(entity);
        data.put(id, entity);
        saveToFile();
        return entity;
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(data.get(id));
    }

    public List<T> findAll() {
        return data.values().stream()
                .toList();
    }

    public boolean existsById(ID id) {
        return data.containsKey(id);
    }

    public boolean deleteById(ID id) {
        if (data.remove(id) != null) {
            saveToFile();
            return true;
        }
        return false;
    }
}
