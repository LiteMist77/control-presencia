package tests.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.DayEvaluator;
import software.ulpgc.presence.architecture.domain.PunchGuard;
import software.ulpgc.presence.architecture.domain.exception.NotInside;
import software.ulpgc.presence.architecture.domain.exception.WorkdayNotFound;
import software.ulpgc.presence.architecture.domain.rules.Tolerance;
import software.ulpgc.presence.architecture.model.event.AttendanceEvent;
import software.ulpgc.presence.architecture.model.event.IncidentRegistered;
import software.ulpgc.presence.architecture.model.event.PunchRecorded;
import software.ulpgc.presence.architecture.model.event.PunchRejected;
import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.model.incident.IncidentType;
import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.punch.PunchOrigin;
import software.ulpgc.presence.architecture.model.punch.PunchType;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.model.report.DayStatus;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.Period;
import software.ulpgc.presence.architecture.model.time.TimeRange;
import software.ulpgc.presence.architecture.operations.FindDayReportOperation;
import software.ulpgc.presence.architecture.operations.FindPeriodReportOperation;
import software.ulpgc.presence.architecture.operations.ListIncidentsOperation;
import software.ulpgc.presence.architecture.operations.ListPunchesOperation;
import software.ulpgc.presence.architecture.operations.RecordPunchOperation;
import software.ulpgc.presence.architecture.operations.RegisterIncidentOperation;
import software.ulpgc.presence.architecture.operations.support.DayReporter;
import software.ulpgc.presence.architecture.operations.support.PersonPeriod;
import software.ulpgc.presence.architecture.ports.persistence.IncidentStore;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;
import software.ulpgc.presence.infrastructure.adapters.event.AttendanceEventPublisher;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryIncidentStore;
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
    private static final LocalDate Sunday = Monday.minusDays(1);

    private final PunchStore punches = new MemoryPunchStore();
    private final IncidentStore incidents = new MemoryIncidentStore();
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
    void a_day_without_schedule_has_no_report() {
        assertThrows(WorkdayNotFound.class,
                () -> findDayReport(at("16:00")).execute(new FindDayReportOperation.Input("ada", Sunday)));
    }

    @Test
    void a_period_has_a_report_for_each_day_with_schedule() {
        FindPeriodReportOperation findPeriodReport = new FindPeriodReportOperation(reporterAt(at("16:00")));

        List<DayReport> reports = findPeriodReport.execute(new PersonPeriod("ada", new Period(Sunday, Monday.plusDays(1))));

        assertEquals(List.of(Monday, Monday.plusDays(1)), reports.stream().map(DayReport::date).toList());
    }

    @Test
    void a_registered_incident_is_announced_and_justifies_the_absence() {
        Incident incident = new RegisterIncidentOperation(incidents, publisher, clockAt(at("07:00")))
                .execute(new RegisterIncidentOperation.Input("ada", Monday, IncidentType.MedicalLeave, "Flu"));

        DayReport report = findDayReport(at("16:00")).execute(new FindDayReportOperation.Input("ada", Monday));

        assertEquals(List.of(new IncidentRegistered(at("07:00"), incident)), events);
        assertEquals(DayStatus.Justified, report.status());
        assertEquals(List.of(incident), report.incidents());
    }

    @Test
    void lists_the_punches_and_the_incidents_of_a_period() {
        Punch punch = record(PunchType.Entry, at("08:00"));
        PersonPeriod mondayOfAda = new PersonPeriod("ada", Period.ofOneDay(Monday));
        PersonPeriod sundayOfAda = new PersonPeriod("ada", Period.ofOneDay(Sunday));

        assertEquals(List.of(punch), new ListPunchesOperation(punches, ZoneOffset.UTC).execute(mondayOfAda));
        assertEquals(List.of(), new ListPunchesOperation(punches, ZoneOffset.UTC).execute(sundayOfAda));
        assertEquals(List.of(), new ListIncidentsOperation(incidents).execute(mondayOfAda));
    }

    private Punch record(PunchType type, Instant now) {
        return recordOf("ada", type, now);
    }

    private Punch recordOf(String personId, PunchType type, Instant now) {
        return new RecordPunchOperation(punches, new PunchGuard(), publisher, clockAt(now))
                .execute(new RecordPunchOperation.Input(personId, type, PunchOrigin.Web));
    }

    private FindDayReportOperation findDayReport(Instant now) {
        return new FindDayReportOperation(reporterAt(now));
    }

    private DayReporter reporterAt(Instant now) {
        return new DayReporter(this::findOfficeWorkday, punches, incidents, DayEvaluator.with(Tolerance.Standard), clockAt(now));
    }

    private Optional<ExpectedWorkday> findOfficeWorkday(String personId, LocalDate date) {
        return Optional.of(date).filter(day -> !day.equals(Sunday)).map(this::createOfficeWorkday);
    }

    private ExpectedWorkday createOfficeWorkday(LocalDate date) {
        Duration days = Duration.ofDays(date.toEpochDay() - Monday.toEpochDay());
        return new ExpectedWorkday(date,
                new TimeRange(at("00:00").plus(days), nextDayAt("00:00").plus(days)),
                List.of(new TimeRange(at("08:00").plus(days), at("15:00").plus(days))));
    }

    private Clock clockAt(Instant now) {
        return Clock.fixed(now, ZoneOffset.UTC);
    }
}
