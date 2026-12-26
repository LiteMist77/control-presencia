package tests.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.Period;
import software.ulpgc.presence.architecture.model.assignment.Person;
import software.ulpgc.presence.architecture.model.assignment.ScheduleAssignments;
import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleAssignmentsTest {
    private static final Person Ada = new Person("P1", "Ada");
    private static final Person Alan = new Person("P2", "Alan");
    private static final Team Kitchen = new Team("T1", "Kitchen", Set.of(Ada, Alan));
    private static final Period January = Period.between("2027-01-01", "2027-01-31");
    private static final Period February = Period.between("2027-02-01", "2027-02-28");
    private static final LocalDate Date = LocalDate.of(2027, 1, 15);
    private static final Schedule Office = new Schedule("Office", date -> Workday.DayOff);
    private static final Schedule Restaurant = new Schedule("Restaurant", date -> Workday.DayOff);

    @Test
    void find_the_schedule_of_a_person_during_its_period() {
        ScheduleAssignments assignments = ScheduleAssignments.empty().assign(new Assignment(Ada, Office, January));

        assertEquals(Optional.of(Office), assignments.findScheduleOf(Ada, Date));
        assertEquals(Optional.empty(), assignments.findScheduleOf(Ada, LocalDate.of(2027, 2, 1)));
        assertEquals(Optional.empty(), assignments.findScheduleOf(Alan, Date));
    }

    @Test
    void find_the_schedule_of_the_team_of_a_person() {
        ScheduleAssignments assignments = ScheduleAssignments.empty().assign(new Assignment(Kitchen, Restaurant, January));

        assertEquals(Optional.of(Restaurant), assignments.findScheduleOf(Alan, Date));
    }

    @Test
    void prefer_the_schedule_of_the_person_to_the_one_of_the_team() {
        ScheduleAssignments assignments = ScheduleAssignments.empty()
                .assign(new Assignment(Kitchen, Restaurant, January))
                .assign(new Assignment(Ada, Office, January));

        assertEquals(Optional.of(Office), assignments.findScheduleOf(Ada, Date));
        assertEquals(Optional.of(Restaurant), assignments.findScheduleOf(Alan, Date));
    }

    @Test
    void reject_two_schedules_for_the_same_person_at_the_same_time() {
        ScheduleAssignments assignments = ScheduleAssignments.empty().assign(new Assignment(Ada, Office, January));

        assertThrows(IllegalArgumentException.class, () -> assignments.assign(new Assignment(Ada, Restaurant, January)));
        assertDoesNotThrow(() -> assignments.assign(new Assignment(Ada, Restaurant, February)));
    }

    @Test
    void do_not_change_when_a_schedule_is_assigned() {
        ScheduleAssignments assignments = ScheduleAssignments.empty();
        assignments.assign(new Assignment(Ada, Office, January));

        assertEquals(Optional.empty(), assignments.findScheduleOf(Ada, Date));
    }
}
