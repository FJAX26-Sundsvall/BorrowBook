package se.chasacademy.fjax26.sundsvall.repository.json;

import se.chasacademy.fjax26.sundsvall.model.Activity;
import se.chasacademy.fjax26.sundsvall.repository.ActivityRepository;

import java.nio.file.Path;

public class JsonActivityRepository extends AbstractJsonRepository<Activity, Long> implements ActivityRepository {

    public JsonActivityRepository(Path path) {
        super(path, Activity.class, Activity::id);
    }
}
