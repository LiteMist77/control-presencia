package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.operations.support.DayReporter;
import software.ulpgc.presence.architecture.operations.support.PersonPeriod;

import java.util.List;

public final class FindPeriodReportOperation implements Operation<PersonPeriod, List<DayReport>> {
    private final DayReporter reporter;

    public FindPeriodReportOperation(DayReporter reporter) {
        this.reporter = reporter;
    }

    @Override
    public List<DayReport> execute(PersonPeriod input) {
        return input.period().days()
                .flatMap(date -> reporter.findReport(input.personId(), date).stream())
                .toList();
    }
}
