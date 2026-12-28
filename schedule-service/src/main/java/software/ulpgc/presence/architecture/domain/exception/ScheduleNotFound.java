package software.ulpgc.presence.architecture.domain.exception;

public final class ScheduleNotFound extends ScheduleRuleViolation {

    public ScheduleNotFound(String name) {
        super("There is no schedule called " + name);
    }
}
