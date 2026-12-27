package software.ulpgc.presence.architecture.ports.persistence;

import software.ulpgc.presence.architecture.model.schedule.Schedule;

import java.util.List;
import java.util.Optional;

public interface ScheduleStore {
    void save(Schedule schedule);

    Optional<Schedule> findByName(String name);

    List<Schedule> findAll();
}
