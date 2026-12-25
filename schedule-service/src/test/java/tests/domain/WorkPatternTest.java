package tests.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.presence.architecture.domain.patterns.ContinuousPattern;
import software.ulpgc.presence.architecture.domain.patterns.OnCallPattern;
import software.ulpgc.presence.architecture.domain.patterns.RotatingShiftPattern;
import software.ulpgc.presence.architecture.domain.patterns.SplitPattern;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WorkPatternTest {
    private static final LocalDate Monday = LocalDate.of(2027, 1, 4);
    private static final LocalDate Sunday = Monday.plusDays(6);
    private static final TimeSlot OfficeHours = TimeSlot.between("08:00", "15:00");
    private static final TimeSlot Lunch = TimeSlot.between("12:00", "16:00");
    private static final TimeSlot Dinner = TimeSlot.between("20:00", "00:00");
    private static final Workday MorningShift = Workday.withSlots(TimeSlot.between("07:00", "15:00"));
    private static final Workday NightShift = Workday.withSlots(TimeSlot.between("23:00", "07:00"));
    private static final TimeSlot WholeDay = TimeSlot.between("09:00", "09:00");

    @Test
    void an_office_works_without_a_break_on_its_working_days() {
        Schedule office = new Schedule("Office", new ContinuousPattern(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), OfficeHours));

        assertEquals(Workday.withSlots(OfficeHours), office.workdayOn(Monday));
        assertEquals(Workday.DayOff, office.workdayOn(Sunday));
    }

    @Test
    void a_restaurant_works_in_two_slots_on_its_working_days() {
        Schedule restaurant = new Schedule("Restaurant", new SplitPattern(Set.of(DayOfWeek.SUNDAY), Lunch, Dinner));

        assertEquals(Workday.withSlots(Lunch, Dinner), restaurant.workdayOn(Sunday));
        assertEquals(Workday.DayOff, restaurant.workdayOn(Monday));
    }

    @ParameterizedTest
    @CsvSource({"16:00, 20:00", "15:00, 20:00", "09:00, 11:00"})
    void a_split_pattern_needs_a_break_between_its_slots(String start, String end) {
        TimeSlot secondSlot = TimeSlot.between(start, end);

        assertThrows(IllegalArgumentException.class, () -> new SplitPattern(Set.of(DayOfWeek.SUNDAY), Lunch, secondSlot));
    }

    @Test
    void hospital_shifts_repeat_when_their_cycle_ends() {
        Schedule nurses = new Schedule("Nurses", new RotatingShiftPattern(Monday, List.of(MorningShift, NightShift, Workday.DayOff)));

        assertEquals(MorningShift, nurses.workdayOn(Monday));
        assertEquals(NightShift, nurses.workdayOn(Monday.plusDays(1)));
        assertEquals(Workday.DayOff, nurses.workdayOn(Monday.plusDays(2)));
        assertEquals(MorningShift, nurses.workdayOn(Monday.plusDays(3)));
        assertEquals(Workday.DayOff, nurses.workdayOn(Monday.minusDays(1)));
    }

    @Test
    void a_shift_rotation_needs_at_least_one_day() {
        assertThrows(IllegalArgumentException.class, () -> new RotatingShiftPattern(Monday, List.of()));
    }

    @Test
    void an_on_call_duty_only_takes_place_on_its_dates() {
        Schedule doctors = new Schedule("Doctors on call", new OnCallPattern(Set.of(Monday), WholeDay));

        assertEquals(Workday.withSlots(WholeDay), doctors.workdayOn(Monday));
        assertEquals(Workday.DayOff, doctors.workdayOn(Monday.plusDays(1)));
    }

    @Test
    void a_schedule_needs_a_name() {
        assertThrows(IllegalArgumentException.class, () -> new Schedule(" ", new OnCallPattern(Set.of(Monday), WholeDay)));
    }
}
