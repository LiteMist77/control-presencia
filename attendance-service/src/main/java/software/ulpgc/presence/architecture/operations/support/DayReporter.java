package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.domain.DayEvaluator;
import software.ulpgc.presence.architecture.model.punch.PunchHistory;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.Period;
import software.ulpgc.presence.architecture.model.time.TimeRange;
import software.ulpgc.presence.architecture.ports.directory.ExpectedWorkdays;
import software.ulpgc.presence.architecture.ports.persistence.IncidentStore;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

public final class DayReporter {
    private static final Duration LongestStay = Duration.ofDays(1);

    private final ExpectedWorkdays workdays;
    private final PunchStore punches;
    private final IncidentStore incidents;
    private final DayEvaluator evaluator;
    private final Clock clock;

    public DayReporter(ExpectedWorkdays workdays, PunchStore punches, IncidentStore incidents, DayEvaluator evaluator, Clock clock) {
        this.workdays = workdays;
        this.punches = punches;
        this.incidents = incidents;
        this.evaluator = evaluator;
        this.clock = clock;
    }

    public Optional<DayReport> findReport(String personId, LocalDate date) {
        return workdays.findWorkdayOf(personId, date).map(workday -> createReport(personId, workday));
    }

    private DayReport createReport(String personId, ExpectedWorkday workday) {
        return evaluator.evaluate(personId, workday, findHistory(personId, workday), clock.instant())
                .withIncidents(incidents.findByPersonDuring(personId, Period.ofOneDay(workday.date())));
    }

    private PunchHistory findHistory(String personId, ExpectedWorkday workday) {
        TimeRange entryPeriod = workday.entryPeriod();
        return new PunchHistory(punches.findByPersonDuring(personId, entryPeriod.endingLater(LongestStay)))
                .enteredDuring(entryPeriod);
    }
}
