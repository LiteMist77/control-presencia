package tests.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.time.Period;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PeriodTest {
    private static final LocalDate Monday = LocalDate.parse("2027-01-04");

    @Test
    void includes_its_first_and_its_last_day() {
        Period period = new Period(Monday, Monday.plusDays(2));

        assertEquals(List.of(Monday, Monday.plusDays(1), Monday.plusDays(2)), period.days().toList());
        assertTrue(period.includes(Monday));
        assertTrue(period.includes(Monday.plusDays(2)));
        assertFalse(period.includes(Monday.plusDays(3)));
    }

    @Test
    void cannot_end_before_it_starts_nor_last_more_than_a_year() {
        assertThrows(IllegalArgumentException.class, () -> new Period(Monday, Monday.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> new Period(Monday, Monday.plusDays(366)));
        assertDoesNotThrow(() -> new Period(Monday, Monday.plusDays(365)));
    }
}
