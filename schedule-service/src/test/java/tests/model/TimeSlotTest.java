package tests.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.presence.architecture.model.schedule.TimeSlot;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class TimeSlotTest {

    @ParameterizedTest
    @CsvSource({
            "08:00, 15:00, 7",
            "22:00, 06:00, 8",
            "09:00, 09:00, 24"
    })
    void measures_its_duration(String start, String end, long hours) {
        assertEquals(Duration.ofHours(hours), TimeSlot.between(start, end).duration());
    }

    @Test
    void knows_whether_it_ends_the_next_day() {
        assertTrue(TimeSlot.between("22:00", "06:00").endsNextDay());
        assertTrue(TimeSlot.between("09:00", "09:00").endsNextDay());
        assertFalse(TimeSlot.between("08:00", "15:00").endsNextDay());
    }

    @ParameterizedTest
    @CsvSource({
            "10:00, 13:00, 12:00, 16:00, true",
            "08:00, 15:00, 10:00, 11:00, true",
            "20:00, 02:00, 23:00, 23:30, true",
            "10:00, 13:00, 13:00, 16:00, false",
            "10:00, 13:00, 17:00, 21:00, false"
    })
    void knows_whether_it_overlaps_with_another(String start, String end, String otherStart, String otherEnd, boolean expected) {
        TimeSlot slot = TimeSlot.between(start, end);
        TimeSlot other = TimeSlot.between(otherStart, otherEnd);

        assertEquals(expected, slot.overlapsWith(other));
        assertEquals(expected, other.overlapsWith(slot));
    }
}
