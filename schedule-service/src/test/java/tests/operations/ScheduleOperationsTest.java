package tests.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyAssigned;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyExists;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotAssigned;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotFound;
import software.ulpgc.presence.architecture.domain.rules.ContinuousPattern;
import software.ulpgc.presence.architecture.model.assignment.Period;
import software.ulpgc.presence.architecture.model.assignment.Person;
import software.ulpgc.presence.architecture.model.event.ScheduleAssigned;
import software.ulpgc.presence.architecture.model.event.ScheduleDefined;
import software.ulpgc.presence.architecture.model.event.ScheduleEvent;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;
import software.ulpgc.presence.architecture.operations.AssignScheduleOperation;
import software.ulpgc.presence.architecture.operations.DefineScheduleOperation;
import software.ulpgc.presence.architecture.operations.FindExpectedWorkdayOperation;
import software.ulpgc.presence.architecture.operations.ListSchedulesOperation;
import software.ulpgc.presence.infrastructure.adapters.event.ScheduleEventPublisher;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryAssignmentStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryScheduleStore;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleOperationsTest {
    private static final Instant Now = Instant.parse("2027-01-01T09:00:00Z");
    private static final LocalDate Monday = LocalDate.of(2027, 1, 4);
    private static final Period January = Period.between("2027-01-01", "2027-01-31");
    private static final Person Ada = new Person("P1");
    private static final TimeSlot OfficeHours = TimeSlot.between("08:00", "15:00");
    private static final WorkPattern OfficePattern =
            new ContinuousPattern(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), OfficeHours);

    private final List<ScheduleEvent> events = new ArrayList<>();
    private DefineScheduleOperation defineSchedule;
    private AssignScheduleOperation assignSchedule;
    private FindExpectedWorkdayOperation findExpectedWorkday;
    private ListSchedulesOperation listSchedules;

    @BeforeEach
    void createOperations() {
        MemoryScheduleStore schedules = new MemoryScheduleStore();
        MemoryAssignmentStore assignments = new MemoryAssignmentStore();
        Clock clock = Clock.fixed(Now, ZoneOffset.UTC);
        ScheduleEventPublisher publisher = new ScheduleEventPublisher();
        publisher.subscribe(events::add);
        defineSchedule = new DefineScheduleOperation(schedules, publisher, clock);
        assignSchedule = new AssignScheduleOperation(schedules, assignments, publisher, clock);
        findExpectedWorkday = new FindExpectedWorkdayOperation(assignments);
        listSchedules = new ListSchedulesOperation(schedules);
    }

    @Test
    void define_a_schedule_and_announce_it() {
        Schedule office = defineOffice();

        assertEquals(List.of(office), listSchedules.execute(null));
        assertEquals(List.of(new ScheduleDefined(Now, office)), events);
    }

    @Test
    void reject_two_schedules_with_the_same_name() {
        defineOffice();

        assertThrows(ScheduleAlreadyExists.class, this::defineOffice);
        assertEquals(1, events.size());
    }

    @Test
    void assign_a_schedule_and_announce_it() {
        defineOffice();
        assignOfficeToAda();

        assertEquals(Workday.withSlots(OfficeHours), workdayOfAdaOn(Monday));
        assertEquals(new ScheduleAssigned(Now, Ada, "Office", January), events.getLast());
    }

    @Test
    void reject_the_assignment_of_an_unknown_schedule() {
        assertThrows(ScheduleNotFound.class, this::assignOfficeToAda);
        assertTrue(events.isEmpty());
    }

    @Test
    void do_not_announce_an_assignment_that_overlaps_with_another() {
        defineOffice();
        assignOfficeToAda();

        assertThrows(ScheduleAlreadyAssigned.class, this::assignOfficeToAda);
        assertEquals(2, events.size());
    }

    @Test
    void tell_apart_a_day_off_from_a_person_without_schedule() {
        defineOffice();
        assignOfficeToAda();

        assertEquals(Workday.DayOff, workdayOfAdaOn(Monday.minusDays(1)));
        assertThrows(ScheduleNotAssigned.class, () -> workdayOfAdaOn(LocalDate.of(2027, 2, 1)));
    }

    private Schedule defineOffice() {
        return defineSchedule.execute(new DefineScheduleOperation.Input("Office", OfficePattern));
    }

    private void assignOfficeToAda() {
        assignSchedule.execute(new AssignScheduleOperation.Input(Ada, "Office", January));
    }

    private Workday workdayOfAdaOn(LocalDate date) {
        return findExpectedWorkday.execute(new FindExpectedWorkdayOperation.Input(Ada, date));
    }
}
