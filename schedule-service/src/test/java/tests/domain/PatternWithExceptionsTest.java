package tests.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.patterns.ContinuousPattern;
import software.ulpgc.presence.architecture.domain.patterns.PatternWithExceptions;
import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatternWithExceptionsTest {
    private static final LocalDate Epiphany = LocalDate.of(2027, 1, 6);
    private static final LocalDate DayBefore = Epiphany.minusDays(1);
    private static final Workday OfficeDay = Workday.withSlots(TimeSlot.between("08:00", "15:00"));
    private static final Workday ShortDay = Workday.withSlots(TimeSlot.between("08:00", "12:00"));

    private final WorkPattern office = new ContinuousPattern(EnumSet.allOf(DayOfWeek.class), TimeSlot.between("08:00", "15:00"));

    @Test
    void nobody_works_on_a_holiday() {
        WorkPattern pattern = PatternWithExceptions.closedOnHolidays(office, Set.of(Epiphany));

        assertEquals(Workday.DayOff, pattern.workdayOn(Epiphany));
        assertEquals(OfficeDay, pattern.workdayOn(DayBefore));
    }

    @Test
    void a_date_can_have_special_hours() {
        WorkPattern pattern = new PatternWithExceptions(office, Map.of(DayBefore, ShortDay));

        assertEquals(ShortDay, pattern.workdayOn(DayBefore));
        assertEquals(OfficeDay, pattern.workdayOn(Epiphany));
    }

    @Test
    void exceptions_can_be_added_on_top_of_others() {
        WorkPattern withHolidays = PatternWithExceptions.closedOnHolidays(office, Set.of(Epiphany));
        WorkPattern pattern = new PatternWithExceptions(withHolidays, Map.of(DayBefore, ShortDay));

        assertEquals(Workday.DayOff, pattern.workdayOn(Epiphany));
        assertEquals(ShortDay, pattern.workdayOn(DayBefore));
    }
}
