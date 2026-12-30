package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.exception.WorkdayNotFound;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.operations.support.DayReporter;

import java.time.LocalDate;

public final class FindDayReportOperation implements Operation<FindDayReportOperation.Input, DayReport> {
    private final DayReporter reporter;

    public FindDayReportOperation(DayReporter reporter) {
        this.reporter = reporter;
    }

    @Override
    public DayReport execute(Input input) {
        return reporter.findReport(input.personId(), input.date())
                .orElseThrow(() -> new WorkdayNotFound(input.personId(), input.date()));
    }

    public record Input(String personId, LocalDate date) {
    }
}
