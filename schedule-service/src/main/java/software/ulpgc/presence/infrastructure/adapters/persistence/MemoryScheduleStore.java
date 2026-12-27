package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.ports.persistence.ScheduleStore;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;

public final class MemoryScheduleStore implements ScheduleStore {
    private final Map<String, Schedule> schedules = new ConcurrentSkipListMap<>();

    @Override
    public void save(Schedule schedule) {
        schedules.put(schedule.name(), schedule);
    }

    @Override
    public Optional<Schedule> findByName(String name) {
        return Optional.ofNullable(schedules.get(name));
    }

    @Override
    public List<Schedule> findAll() {
        return List.copyOf(schedules.values());
    }
}
