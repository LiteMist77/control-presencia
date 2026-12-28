package software.ulpgc.presence.architecture.domain.exception;

public final class ScheduleAlreadyExists extends ScheduleRuleViolation {

    public ScheduleAlreadyExists(String name) {
        super("There is already a schedule called " + name);
    }
}
