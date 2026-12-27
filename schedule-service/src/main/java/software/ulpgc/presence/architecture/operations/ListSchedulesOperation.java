package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.ports.persistence.ScheduleStore;

import java.util.List;

public final class ListSchedulesOperation implements Operation<Void, List<Schedule>> {
    private final ScheduleStore schedules;

    public ListSchedulesOperation(ScheduleStore schedules) {
        this.schedules = schedules;
    }

    @Override
    public List<Schedule> execute(Void input) {
        return schedules.findAll();
    }
}
