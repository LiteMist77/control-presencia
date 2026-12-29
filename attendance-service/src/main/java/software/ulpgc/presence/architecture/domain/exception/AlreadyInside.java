package software.ulpgc.presence.architecture.domain.exception;

public final class AlreadyInside extends AttendanceRuleViolation {

    public AlreadyInside(String personId) {
        super(personId + " has already clocked in");
    }
}
