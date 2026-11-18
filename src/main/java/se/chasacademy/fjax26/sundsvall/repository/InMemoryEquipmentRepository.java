package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Equipment;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class InMemoryEquipmentRepository implements EquipmentRepository {
    private final Map<UUID, Equipment> equipment = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();


    @Override
    public Optional<Equipment> findById(UUID id) {
        lock.lock();
        try {
            return Optional.ofNullable(equipment.get(id));
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Equipment> findAll() {
        lock.lock();
        try {
            return List.copyOf(equipment.values());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean deleteById(UUID id) {
        lock.lock();
        try {
            return equipment.remove(id) != null;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Equipment save(Equipment equipment) {
        lock.lock();
        try {
            this.equipment.put(equipment.getId(), equipment);
            return equipment;
        } finally {
            lock.unlock();
        }
    }
}
