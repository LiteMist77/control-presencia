package software.ulpgc.presence.architecture.domain.exception;

import software.ulpgc.presence.architecture.model.assignment.Period;

public final class ScheduleAlreadyAssigned extends ScheduleRuleViolation {

    public ScheduleAlreadyAssigned(Period period) {
        super("There is already a schedule assigned between " + period.firstDay() + " and " + period.lastDay());
    }
}
