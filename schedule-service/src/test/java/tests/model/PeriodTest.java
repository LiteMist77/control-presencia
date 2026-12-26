package tests.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import software.ulpgc.presence.architecture.model.assignment.Period;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PeriodTest {
    private final Period january = Period.between("2027-01-01", "2027-01-31");

    @ParameterizedTest
    @CsvSource({"2026-12-31, false", "2027-01-01, true", "2027-01-31, true", "2027-02-01, false"})
    void includes_its_first_and_last_day(LocalDate date, boolean expected) {
        assertEquals(expected, january.includes(date));
    }

    @ParameterizedTest
    @CsvSource({"2027-01-31, 2027-02-10, true", "2027-01-10, 2027-01-12, true", "2027-02-01, 2027-02-10, false"})
    void knows_whether_it_overlaps_with_another(String start, String end, boolean expected) {
        assertEquals(expected, january.overlapsWith(Period.between(start, end)));
        assertEquals(expected, Period.between(start, end).overlapsWith(january));
    }

    @Test
    void cannot_end_before_it_starts() {
        assertThrows(IllegalArgumentException.class, () -> Period.between("2027-01-31", "2027-01-01"));
    }
}
