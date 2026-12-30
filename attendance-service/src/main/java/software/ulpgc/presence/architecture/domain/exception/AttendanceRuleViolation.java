package software.ulpgc.presence.architecture.domain.exception;

public abstract sealed class AttendanceRuleViolation extends RuntimeException
        permits AlreadyInside, NotInside, WorkdayNotFound {

    protected AttendanceRuleViolation(String reason) {
        super(reason);
    }
}
