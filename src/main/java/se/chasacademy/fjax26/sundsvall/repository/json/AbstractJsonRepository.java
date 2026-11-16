package se.chasacademy.fjax26.sundsvall.repository.json;


import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/// Abstract base class for all JsonRepos
/// @param <T> eg., Category.class, Equipment.class
/// @param <ID> eg., ID of Category or Equipment


public abstract class AbstractJsonRepository<T, ID> {

    private final Path filePath;
    private final Class<T> saveClass;
    private final Function<T, ID> idExtractor;
    private final ObjectMapper mapper = JsonConfig.getMapper();
    protected final Map<ID, T> data = new HashMap<>();

    protected AbstractJsonRepository(Path filePath, Class<T> saveClass, Function<T, ID> idExtractor) {
        this.filePath = Objects.requireNonNull(filePath, "FilePath cannot be null");
        this.saveClass = Objects.requireNonNull(saveClass, "SaveClass cannot be null");
        this.idExtractor = Objects.requireNonNull(idExtractor, "IdExtractor cannot be null");
        initializeStorage();
    }

    private void initializeStorage() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
        } catch (IOException e) {
        throw new StorageException("Failed to initialize storage");
        }

        if (Files.exists(filePath)) {
            loadFromFile();
        } else {
            saveToFile(data.values());
        }
    }

    private void saveToFile(Collection<T> entitiesToSave) {
        Path parentDir = filePath.toAbsolutePath().getParent();
        Path tempFile = null;

        try {
            tempFile = Files.createTempFile(parentDir, filePath.getFileName().toString(), ".tmp");

            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                mapper.writeValue(writer, entitiesToSave);
            }

            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignore) {}
            }
           throw new StorageException("Failed to write JSON data to: " + filePath);
        }
    }

    private void loadFromFile() {

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String content = reader.lines()
                    .collect(Collectors.joining("\n"));
            data.clear();

            if (content.isBlank()) {
                return;
            }

            CollectionType listType = mapper.getTypeFactory().constructCollectionType(List.class, saveClass);
            List<T> loadedData = mapper.readValue(content, listType);

            if (loadedData != null) {
                loadedData.forEach(d -> data.put(idExtractor.apply(d), d));
            }
        } catch (JacksonException e) {
            data.clear();
            IO.println(String.format("WARNING: Corrupt JSON in %s (%s). Starting with empty repository.", filePath, e.getOriginalMessage()));
        } catch (IOException e) {
            throw new StorageException("Failed to read JSON data from: " + filePath);
        }
    }

    public T save(T entity) {
        Objects.requireNonNull(entity, "Entity cannot be null");

        ID id = idExtractor.apply(entity);
        Map<ID, T> updatedData = new HashMap<>(data);
        updatedData.put(id, entity);

        saveToFile(updatedData.values());
        data.put(id, entity);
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
        if (!data.containsKey(id)) {
            return false;
        }

        Map<ID, T> updatedData = new HashMap<>(data);
        updatedData.remove(id);

        saveToFile(updatedData.values());
        data.remove(id);
        return true;
    }
}
