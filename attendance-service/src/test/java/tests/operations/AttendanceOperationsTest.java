package tests.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.DayEvaluator;
import software.ulpgc.presence.architecture.domain.PunchGuard;
import software.ulpgc.presence.architecture.domain.exception.NotInside;
import software.ulpgc.presence.architecture.domain.rules.Tolerance;
import software.ulpgc.presence.architecture.model.event.AttendanceEvent;
import software.ulpgc.presence.architecture.model.event.PunchRecorded;
import software.ulpgc.presence.architecture.model.event.PunchRejected;
import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.punch.PunchOrigin;
import software.ulpgc.presence.architecture.model.punch.PunchType;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.model.report.DayStatus;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.TimeRange;
import software.ulpgc.presence.architecture.operations.FindDayReportOperation;
import software.ulpgc.presence.architecture.operations.FindPeriodReportOperation;
import software.ulpgc.presence.architecture.operations.RecordPunchOperation;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;
import software.ulpgc.presence.infrastructure.adapters.event.AttendanceEventPublisher;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryPunchStore;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static tests.Times.*;

class AttendanceOperationsTest {
    private final PunchStore punches = new MemoryPunchStore();
    private final List<AttendanceEvent> events = new ArrayList<>();
    private final AttendanceEventPublisher publisher = new AttendanceEventPublisher();

    @BeforeEach
    void listenToEvents() {
        publisher.subscribe(events::add);
    }

    @Test
    void records_a_punch_with_the_time_of_the_clock_and_announces_it() {
        Punch punch = record(PunchType.Entry, at("08:00"));

        assertEquals(entry(at("08:00")), punch);
        assertEquals(Optional.of(punch), punches.findLastOf("ada"));
        assertEquals(List.of(new PunchRecorded(at("08:00"), punch)), events);
    }

    @Test
    void a_rejected_punch_is_not_saved_but_it_is_announced() {
        assertThrows(NotInside.class, () -> record(PunchType.Exit, at("08:00")));

        assertEquals(Optional.empty(), punches.findLastOf("ada"));
        assertEquals(List.of(new PunchRejected(at("08:00"), exit(at("08:00")), "ada has not clocked in")), events);
    }

    @Test
    void each_person_has_their_own_punches() {
        record(PunchType.Entry, at("08:00"));

        assertDoesNotThrow(() -> recordOf("alan", PunchType.Entry, at("08:01")));
    }

    @Test
    void compares_the_punches_of_a_day_with_the_expected_workday() {
        record(PunchType.Entry, at("08:30"));
        record(PunchType.Exit, at("15:20"));

        DayReport report = findDayReport(at("16:00")).execute(new FindDayReportOperation.Input("ada", Monday));

        assertEquals(DayStatus.Finished, report.status());
        assertEquals(Duration.ofMinutes(30), report.delay());
        assertEquals(Duration.ofMinutes(-10), report.balance());
    }

    @Test
    void someone_who_arrives_very_early_is_not_absent() {
        record(PunchType.Entry, at("05:30"));

        DayReport report = findDayReport(at("09:00")).execute(new FindDayReportOperation.Input("ada", Monday));

        assertEquals(DayStatus.Working, report.status());
    }

    @Test
    void a_period_has_a_report_for_each_day() {
        FindPeriodReportOperation findPeriodReport = new FindPeriodReportOperation(findDayReport(at("16:00")));

        List<DayReport> reports = findPeriodReport.execute(
                new FindPeriodReportOperation.Input("ada", Monday, Monday.plusDays(2)));

        assertEquals(List.of(Monday, Monday.plusDays(1), Monday.plusDays(2)), reports.stream().map(DayReport::date).toList());
    }

    @Test
    void a_period_cannot_end_before_it_starts() {
        assertThrows(IllegalArgumentException.class,
                () -> new FindPeriodReportOperation.Input("ada", Monday, Monday.minusDays(1)));
    }

    private Punch record(PunchType type, Instant now) {
        return recordOf("ada", type, now);
    }

    private Punch recordOf(String personId, PunchType type, Instant now) {
        return new RecordPunchOperation(punches, new PunchGuard(), publisher, clockAt(now))
                .execute(new RecordPunchOperation.Input(personId, type, PunchOrigin.Web));
    }

    private FindDayReportOperation findDayReport(Instant now) {
        return new FindDayReportOperation(this::officeWorkday, punches, DayEvaluator.with(Tolerance.Standard), clockAt(now));
    }

    private ExpectedWorkday officeWorkday(String personId, LocalDate date) {
        Duration days = Duration.ofDays(date.toEpochDay() - Monday.toEpochDay());
        return new ExpectedWorkday(date,
                new TimeRange(at("00:00").plus(days), nextDayAt("00:00").plus(days)),
                List.of(new TimeRange(at("08:00").plus(days), at("15:00").plus(days))));
    }

    private Clock clockAt(Instant now) {
        return Clock.fixed(now, ZoneOffset.UTC);
    }
}
