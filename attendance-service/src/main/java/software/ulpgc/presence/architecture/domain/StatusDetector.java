package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.domain.rules.Tolerance;
import software.ulpgc.presence.architecture.model.punch.PunchHistory;
import software.ulpgc.presence.architecture.model.report.DayStatus;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;

import java.time.Instant;

public final class StatusDetector {
    private final Tolerance tolerance;

    public StatusDetector(Tolerance tolerance) {
        this.tolerance = tolerance;
    }

    public DayStatus detectStatus(ExpectedWorkday workday, PunchHistory history, Instant now) {
        if (history.endsInside()) return isExitMissing(workday, now) ? DayStatus.MissingExit : DayStatus.Working;
        if (workday.isDayOff()) return DayStatus.DayOff;
        if (history.isEmpty()) return isTooLateToArrive(workday, now) ? DayStatus.Absent : DayStatus.NotStarted;
        return now.isBefore(workday.workingPeriod().end()) ? DayStatus.Away : DayStatus.Finished;
    }

    private boolean isExitMissing(ExpectedWorkday workday, Instant now) {
        return now.isAfter(workday.workingPeriod().end().plus(tolerance.onExit()));
    }

    private boolean isTooLateToArrive(ExpectedWorkday workday, Instant now) {
        return now.isAfter(workday.workingPeriod().start().plus(tolerance.onArrival()));
    }
}
