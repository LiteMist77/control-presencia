package software.ulpgc.presence.architecture.domain.exception;

public final class TeamAlreadyExists extends ScheduleRuleViolation {

    public TeamAlreadyExists(String name) {
        super("There is already a team called " + name);
    }
}
