package tests.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.DayEvaluator;
import software.ulpgc.presence.architecture.domain.rules.Tolerance;
import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.punch.PunchHistory;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.model.report.DayStatus;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static tests.Times.*;

class DayEvaluatorTest {
    private static final ExpectedWorkday Office = workdayWith(range("08:00", "15:00"));
    private static final ExpectedWorkday Restaurant = workdayWith(range("12:00", "16:00"), range("20:00", "23:00"));
    private static final ExpectedWorkday NightShift = workdayWith(new TimeRange(at("23:00"), nextDayAt("07:00")));
    private static final ExpectedWorkday DayOff = workdayWith();

    private final DayEvaluator evaluator = DayEvaluator.with(Tolerance.Standard);

    @Test
    void a_complete_day_has_no_deviations() {
        DayReport report = evaluate(Office, at("18:00"), entry(at("08:00")), exit(at("15:00")));

        assertEquals(new DayReport("ada", Monday, DayStatus.Finished,
                Duration.ofHours(7), Duration.ofHours(7), Duration.ZERO, Duration.ZERO, List.of()), report);
        assertEquals(Duration.ZERO, report.balance());
    }

    @Test
    void a_few_minutes_are_forgiven_but_a_real_delay_counts_from_the_start() {
        assertEquals(Duration.ZERO, evaluate(Office, at("09:00"), entry(at("08:10"))).delay());
        assertEquals(Duration.ofMinutes(11), evaluate(Office, at("09:00"), entry(at("08:11"))).delay());
    }

    @Test
    void leaving_early_counts_only_when_the_slot_is_over() {
        assertEquals(Duration.ZERO, evaluate(Office, at("14:30"), entry(at("08:00")), exit(at("14:00"))).earlyDeparture());

        DayReport report = evaluate(Office, at("15:00"), entry(at("08:00")), exit(at("14:00")));
        assertEquals(Duration.ofHours(1), report.earlyDeparture());
        assertEquals(Duration.ofHours(-1), report.balance());
    }

    @Test
    void each_slot_of_a_split_day_is_measured_on_its_own() {
        DayReport report = evaluate(Restaurant, nextDayAt("10:00"),
                entry(at("12:15")), exit(at("16:00")), entry(at("20:20")), exit(at("22:30")));

        assertEquals(Duration.ofMinutes(35), report.delay());
        assertEquals(Duration.ofMinutes(30), report.earlyDeparture());
        assertEquals(Duration.ofMinutes(225 + 130), report.workedTime());
    }

    @Test
    void a_night_shift_belongs_to_the_day_it_starts() {
        DayReport report = evaluate(NightShift, nextDayAt("12:00"), entry(at("22:55")), exit(nextDayAt("07:00")));

        assertEquals(DayStatus.Finished, report.status());
        assertEquals(Duration.ofMinutes(485), report.workedTime());
    }

    @Test
    void the_status_changes_during_the_day() {
        assertEquals(DayStatus.NotStarted, evaluate(Office, at("08:10")).status());
        assertEquals(DayStatus.Absent, evaluate(Office, at("08:11")).status());
        assertEquals(DayStatus.Working, evaluate(Office, at("12:00"), entry(at("08:00"))).status());
        assertEquals(DayStatus.Away, evaluate(Restaurant, at("18:00"), entry(at("12:00")), exit(at("16:00"))).status());
        assertEquals(DayStatus.DayOff, evaluate(DayOff, at("12:00")).status());
    }

    @Test
    void a_forgotten_exit_counts_until_the_end_of_the_schedule() {
        DayReport report = evaluate(Office, at("16:01"), entry(at("08:00")));

        assertEquals(DayStatus.MissingExit, report.status());
        assertEquals(Duration.ofHours(7), report.workedTime());
    }

    private DayReport evaluate(ExpectedWorkday workday, Instant now, Punch... punches) {
        return evaluator.evaluate("ada", workday, new PunchHistory(List.of(punches)), now);
    }
}
