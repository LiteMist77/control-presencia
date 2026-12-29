package tests.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.punch.PunchHistory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static tests.Times.*;

class PunchHistoryTest {

    @Test
    void pairs_each_entry_with_the_exit_that_follows() {
        PunchHistory history = new PunchHistory(List.of(
                exit(at("16:00")), entry(at("12:00")), entry(at("20:00")), exit(at("23:00"))));

        assertEquals(List.of(range("12:00", "16:00"), range("20:00", "23:00")), history.staysClosedAt(nextDayAt("10:00")));
    }

    @Test
    void an_entry_without_exit_lasts_until_the_closing_time() {
        PunchHistory history = new PunchHistory(List.of(entry(at("08:00"))));

        assertTrue(history.endsInside());
        assertEquals(List.of(range("08:00", "10:00")), history.staysClosedAt(at("10:00")));
    }

    @Test
    void keeps_the_exit_of_an_entry_made_during_the_period() {
        PunchHistory history = new PunchHistory(List.of(
                exit(at("07:00")), entry(at("08:00")), exit(at("15:10")), entry(at("18:00"))));

        assertEquals(List.of(entry(at("08:00")), exit(at("15:10"))),
                history.enteredDuring(range("07:30", "15:00")).punches());
    }
}
