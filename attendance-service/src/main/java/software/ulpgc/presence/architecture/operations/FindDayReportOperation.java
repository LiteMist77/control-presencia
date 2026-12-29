package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.DayEvaluator;
import software.ulpgc.presence.architecture.model.punch.PunchHistory;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.TimeRange;
import software.ulpgc.presence.architecture.ports.directory.ExpectedWorkdays;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;

public final class FindDayReportOperation implements Operation<FindDayReportOperation.Input, DayReport> {
    private static final Duration LongestStay = Duration.ofDays(1);

    private final ExpectedWorkdays workdays;
    private final PunchStore punches;
    private final DayEvaluator evaluator;
    private final Clock clock;

    public FindDayReportOperation(ExpectedWorkdays workdays, PunchStore punches, DayEvaluator evaluator, Clock clock) {
        this.workdays = workdays;
        this.punches = punches;
        this.evaluator = evaluator;
        this.clock = clock;
    }

    @Override
    public DayReport execute(Input input) {
        ExpectedWorkday workday = workdays.findWorkdayOf(input.personId(), input.date());
        return evaluator.evaluate(input.personId(), workday, findHistory(input.personId(), workday), clock.instant());
    }

    private PunchHistory findHistory(String personId, ExpectedWorkday workday) {
        TimeRange entryPeriod = workday.entryPeriod();
        return new PunchHistory(punches.findByPersonDuring(personId, entryPeriod.endingLater(LongestStay)))
                .enteredDuring(entryPeriod);
    }

    public record Input(String personId, LocalDate date) {
    }
}
