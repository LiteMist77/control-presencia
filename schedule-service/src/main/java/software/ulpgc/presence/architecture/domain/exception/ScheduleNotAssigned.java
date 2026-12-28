package software.ulpgc.presence.architecture.domain.exception;

import software.ulpgc.presence.architecture.model.assignment.Person;

import java.time.LocalDate;

public final class ScheduleNotAssigned extends ScheduleRuleViolation {

    public ScheduleNotAssigned(Person person, LocalDate date) {
        super(person.id() + " has no schedule assigned on " + date);
    }
}
