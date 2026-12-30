package tests.directory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.TimeRange;
import software.ulpgc.presence.infrastructure.adapters.deserializer.ExpectedWorkdayDeserializer;
import software.ulpgc.presence.infrastructure.adapters.directory.HttpExpectedWorkdays;
import software.ulpgc.presence.infrastructure.adapters.directory.ScheduleServiceUnavailable;

import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static tests.Times.*;

class HttpExpectedWorkdaysTest {
    private static final ZoneId Canary = ZoneId.of("Atlantic/Canary");

    private final FakeScheduleService scheduleService = new FakeScheduleService();

    @AfterEach
    void stopScheduleService() {
        scheduleService.stop();
    }

    @Test
    void reads_the_slots_of_a_day() {
        scheduleService.answer(200, "{'date': '2027-01-04', 'slots': [{'start': '08:00', 'end': '15:00'}]}");

        assertEquals(Optional.of(workdayWith(range("08:00", "15:00"))), findWorkday(Canary));
        assertEquals("/api/people/ada%20l/workday?date=2027-01-04", scheduleService.lastRequest());
    }

    @Test
    void a_night_shift_ends_the_next_day() {
        scheduleService.answer(200, "{'date': '2027-01-04', 'slots': [{'start': '22:00', 'end': '06:00'}]}");

        TimeRange night = findWorkday(Canary).orElseThrow().slots().getFirst();
        assertEquals(new TimeRange(at("22:00"), nextDayAt("06:00")), night);
    }

    @Test
    void the_same_hour_is_another_instant_in_another_time_zone() {
        scheduleService.answer(200, "{'date': '2027-01-04', 'slots': [{'start': '08:00', 'end': '15:00'}]}");

        TimeRange morning = findWorkday(ZoneId.of("Europe/Madrid")).orElseThrow().slots().getFirst();
        assertEquals(range("07:00", "14:00"), morning);
    }

    @Test
    void a_person_without_schedule_has_no_workday() {
        scheduleService.answer(404, "{'error': 'ada has no schedule'}");

        assertEquals(Optional.empty(), findWorkday(Canary));
    }

    @Test
    void tells_that_the_schedules_are_not_available() {
        scheduleService.answer(500, "");
        assertThrows(ScheduleServiceUnavailable.class, () -> findWorkday(Canary));

        scheduleService.stop();
        assertThrows(ScheduleServiceUnavailable.class, () -> findWorkday(Canary));
    }

    private Optional<ExpectedWorkday> findWorkday(ZoneId zone) {
        return new HttpExpectedWorkdays(scheduleService.address(), new ExpectedWorkdayDeserializer(zone))
                .findWorkdayOf("ada l", Monday);
    }
}
