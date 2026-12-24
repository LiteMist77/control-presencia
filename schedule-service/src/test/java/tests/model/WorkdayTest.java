package tests.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkdayTest {
    private static final TimeSlot Morning = TimeSlot.between("10:00", "14:00");
    private static final TimeSlot Evening = TimeSlot.between("17:00", "21:00");

    @Test
    void adds_up_the_time_of_its_slots() {
        assertEquals(Duration.ofHours(8), Workday.withSlots(Morning, Evening).expectedWorkingTime());
    }

    @Test
    void sorts_its_slots_by_start_time() {
        assertEquals(List.of(Morning, Evening), Workday.withSlots(Evening, Morning).slots());
    }

    @Test
    void rejects_slots_that_overlap() {
        TimeSlot noon = TimeSlot.between("13:00", "18:00");

        assertThrows(IllegalArgumentException.class, () -> Workday.withSlots(Morning, noon));
    }

    @Test
    void rejects_a_slot_that_overlaps_with_one_that_is_not_next_to_it() {
        TimeSlot wholeDay = TimeSlot.between("08:00", "22:00");

        assertThrows(IllegalArgumentException.class, () -> Workday.withSlots(Evening, Morning, wholeDay));
    }

    @Test
    void is_a_day_off_when_it_has_no_slots() {
        assertTrue(Workday.DayOff.isDayOff());
        assertEquals(Duration.ZERO, Workday.DayOff.expectedWorkingTime());
        assertFalse(Workday.withSlots(Morning).isDayOff());
    }
}
