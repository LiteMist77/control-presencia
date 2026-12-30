package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.domain.rules.DeviationRule;
import software.ulpgc.presence.architecture.domain.rules.EarlyDeparture;
import software.ulpgc.presence.architecture.domain.rules.LateArrival;
import software.ulpgc.presence.architecture.domain.rules.Tolerance;
import software.ulpgc.presence.architecture.model.punch.PunchHistory;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.model.report.DayStatus;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class DayEvaluator {
    private final StatusDetector statusDetector;
    private final DeviationRule lateArrival;
    private final DeviationRule earlyDeparture;

    public DayEvaluator(StatusDetector statusDetector, DeviationRule lateArrival, DeviationRule earlyDeparture) {
        this.statusDetector = statusDetector;
        this.lateArrival = lateArrival;
        this.earlyDeparture = earlyDeparture;
    }

    public static DayEvaluator with(Tolerance tolerance) {
        return new DayEvaluator(new StatusDetector(tolerance), new LateArrival(tolerance), new EarlyDeparture());
    }

    public DayReport evaluate(String personId, ExpectedWorkday workday, PunchHistory history, Instant now) {
        DayStatus status = statusDetector.detectStatus(workday, history, now);
        List<TimeRange> stays = history.staysClosedAt(closingTime(status, workday, now));
        return new DayReport(
                personId,
                workday.date(),
                status,
                workday.expectedTime(),
                totalDuration(stays),
                lateArrival.measureAll(workday.slots(), stays),
                earlyDeparture.measureAll(workday.slotsEndedBy(now), stays),
                List.of()
        );
    }

    private Instant closingTime(DayStatus status, ExpectedWorkday workday, Instant now) {
        return status == DayStatus.MissingExit ? workday.workingPeriod().end() : now;
    }

    private Duration totalDuration(List<TimeRange> stays) {
        return stays.stream().map(TimeRange::duration).reduce(Duration.ZERO, Duration::plus);
    }
}
