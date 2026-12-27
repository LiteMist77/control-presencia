package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotAssigned;
import software.ulpgc.presence.architecture.model.assignment.Person;
import software.ulpgc.presence.architecture.model.schedule.Workday;
import software.ulpgc.presence.architecture.ports.persistence.AssignmentStore;

import java.time.LocalDate;

public final class FindExpectedWorkdayOperation implements Operation<FindExpectedWorkdayOperation.Input, Workday> {
    private final AssignmentStore assignments;

    public FindExpectedWorkdayOperation(AssignmentStore assignments) {
        this.assignments = assignments;
    }

    @Override
    public Workday execute(Input input) {
        return assignments.loadAll()
                .findScheduleOf(input.person(), input.date())
                .map(schedule -> schedule.workdayOn(input.date()))
                .orElseThrow(() -> new ScheduleNotAssigned(input.person(), input.date()));
    }

    public record Input(Person person, LocalDate date) {
    }
}
