package software.ulpgc.presence.architecture.domain.exception;

import java.time.LocalDate;

public final class WorkdayNotFound extends AttendanceRuleViolation {

    public WorkdayNotFound(String personId, LocalDate date) {
        super(personId + " has no schedule on " + date);
    }
}
