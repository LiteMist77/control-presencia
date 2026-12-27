package software.ulpgc.presence.architecture.domain.exception;

import software.ulpgc.presence.architecture.model.assignment.Person;

import java.time.LocalDate;

public final class ScheduleNotAssigned extends RuntimeException {

    public ScheduleNotAssigned(Person person, LocalDate date) {
        super(person.name() + " has no schedule assigned on " + date);
    }
}
