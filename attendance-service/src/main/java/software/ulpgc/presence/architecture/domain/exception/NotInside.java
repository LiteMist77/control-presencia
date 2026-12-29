package software.ulpgc.presence.architecture.domain.exception;

public final class NotInside extends AttendanceRuleViolation {

    public NotInside(String personId) {
        super(personId + " has not clocked in");
    }
}
