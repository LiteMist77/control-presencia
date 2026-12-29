package tests.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static tests.Times.*;

class TimeRangeTest {

    @Test
    void includes_its_start_but_not_its_end() {
        assertTrue(range("08:00", "15:00").contains(at("08:00")));
        assertFalse(range("08:00", "15:00").contains(at("15:00")));
    }

    @Test
    void two_ranges_that_only_touch_do_not_overlap() {
        assertTrue(range("08:00", "15:00").overlapsWith(range("14:00", "16:00")));
        assertFalse(range("08:00", "15:00").overlapsWith(range("15:00", "16:00")));
    }

    @Test
    void cannot_end_before_it_starts() {
        assertThrows(IllegalArgumentException.class, () -> range("15:00", "08:00"));
    }
}
