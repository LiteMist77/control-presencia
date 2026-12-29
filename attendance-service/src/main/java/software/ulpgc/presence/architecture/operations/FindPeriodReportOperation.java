package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.model.report.DayReport;

import java.time.LocalDate;
import java.util.List;

public final class FindPeriodReportOperation implements Operation<FindPeriodReportOperation.Input, List<DayReport>> {
    private final FindDayReportOperation findDayReport;

    public FindPeriodReportOperation(FindDayReportOperation findDayReport) {
        this.findDayReport = findDayReport;
    }

    @Override
    public List<DayReport> execute(Input input) {
        return input.firstDay().datesUntil(input.lastDay().plusDays(1))
                .map(date -> findDayReport.execute(new FindDayReportOperation.Input(input.personId(), date)))
                .toList();
    }

    public record Input(String personId, LocalDate firstDay, LocalDate lastDay) {
        private static final int MaxDays = 366;

        public Input {
            if (lastDay.isBefore(firstDay)) throw new IllegalArgumentException("A period cannot end before it starts");
            if (!lastDay.isBefore(firstDay.plusDays(MaxDays))) throw new IllegalArgumentException("A period lasts a year at most");
        }
    }
}
