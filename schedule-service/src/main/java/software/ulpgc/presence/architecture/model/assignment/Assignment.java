package software.ulpgc.presence.architecture.model.assignment;

import software.ulpgc.presence.architecture.model.schedule.Schedule;

import java.time.LocalDate;

public record Assignment(Assignee assignee, Schedule schedule, Period period) {

    public boolean appliesTo(Person person, LocalDate date) {
        return assignee.includes(person) && period.includes(date);
    }

    public boolean isAssignedDirectlyTo(Person person) {
        return assignee.equals(person);
    }

    public boolean conflictsWith(Assignment other) {
        return assignee.equals(other.assignee) && period.overlapsWith(other.period);
    }
}
