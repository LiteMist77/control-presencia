package software.ulpgc.presence.architecture.domain.exception;

public abstract sealed class ScheduleRuleViolation extends RuntimeException
        permits ScheduleNotFound, ScheduleNotAssigned, TeamNotFound,
                ScheduleAlreadyExists, ScheduleAlreadyAssigned, TeamAlreadyExists {

    protected ScheduleRuleViolation(String reason) {
        super(reason);
    }
}
