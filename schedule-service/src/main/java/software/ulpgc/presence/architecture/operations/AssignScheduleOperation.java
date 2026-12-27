package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyAssigned;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotFound;
import software.ulpgc.presence.architecture.events.ScheduleEventPublisher;
import software.ulpgc.presence.architecture.model.assignment.Assignee;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.Period;
import software.ulpgc.presence.architecture.model.event.ScheduleAssigned;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.ports.persistence.AssignmentStore;
import software.ulpgc.presence.architecture.ports.persistence.ScheduleStore;

import java.time.Clock;

public final class AssignScheduleOperation implements Operation<AssignScheduleOperation.Input, Assignment> {
    private final ScheduleStore schedules;
    private final AssignmentStore assignments;
    private final ScheduleEventPublisher publisher;
    private final Clock clock;

    public AssignScheduleOperation(ScheduleStore schedules, AssignmentStore assignments, ScheduleEventPublisher publisher, Clock clock) {
        this.schedules = schedules;
        this.assignments = assignments;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Assignment execute(Input input) {
        Assignment assignment = new Assignment(input.assignee(), findSchedule(input.scheduleName()), input.period());
        if (assignments.loadAll().hasConflictWith(assignment)) throw new ScheduleAlreadyAssigned(input.period());
        assignments.save(assignment);
        publisher.publish(new ScheduleAssigned(clock.instant(), input.assignee(), input.scheduleName(), input.period()));
        return assignment;
    }

    private Schedule findSchedule(String name) {
        return schedules.findByName(name).orElseThrow(() -> new ScheduleNotFound(name));
    }

    public record Input(Assignee assignee, String scheduleName, Period period) {
    }
}
