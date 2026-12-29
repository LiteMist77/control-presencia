package software.ulpgc.presence.architecture.domain.exception;

public abstract sealed class AttendanceRuleViolation extends RuntimeException
        permits AlreadyInside, NotInside {

    protected AttendanceRuleViolation(String reason) {
        super(reason);
    }
}
