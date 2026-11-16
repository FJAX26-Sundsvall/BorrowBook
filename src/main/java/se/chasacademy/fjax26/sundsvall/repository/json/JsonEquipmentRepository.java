package se.chasacademy.fjax26.sundsvall.repository.json;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;

import java.nio.file.Path;
import java.util.UUID;

public class JsonEquipmentRepository extends AbstractJsonRepository<Equipment, UUID> implements EquipmentRepository {

    public JsonEquipmentRepository(Path path) {
        super(path, Equipment.class, Equipment::getId);
    }

}
