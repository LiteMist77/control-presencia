package software.ulpgc.presence.architecture.domain.exception;

public final class TeamNotFound extends ScheduleRuleViolation {

    public TeamNotFound(String name) {
        super("There is no team called " + name);
    }
}
