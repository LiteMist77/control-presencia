package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyExists;
import software.ulpgc.presence.architecture.events.ScheduleEventPublisher;
import software.ulpgc.presence.architecture.model.event.ScheduleDefined;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.ports.persistence.ScheduleStore;

import java.time.Clock;

public final class DefineScheduleOperation implements Operation<DefineScheduleOperation.Input, Schedule> {
    private final ScheduleStore schedules;
    private final ScheduleEventPublisher publisher;
    private final Clock clock;

    public DefineScheduleOperation(ScheduleStore schedules, ScheduleEventPublisher publisher, Clock clock) {
        this.schedules = schedules;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Schedule execute(Input input) {
        if (schedules.findByName(input.name()).isPresent()) throw new ScheduleAlreadyExists(input.name());
        Schedule schedule = new Schedule(input.name(), input.pattern());
        schedules.save(schedule);
        publisher.publish(new ScheduleDefined(clock.instant(), schedule));
        return schedule;
    }

    public record Input(String name, WorkPattern pattern) {
    }
}
