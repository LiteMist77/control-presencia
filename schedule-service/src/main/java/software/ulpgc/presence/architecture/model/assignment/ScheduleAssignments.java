package software.ulpgc.presence.architecture.model.assignment;

import software.ulpgc.presence.architecture.model.schedule.Schedule;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record ScheduleAssignments(List<Assignment> assignments) {

    public ScheduleAssignments {
        assignments = List.copyOf(assignments);
    }

    public static ScheduleAssignments empty() {
        return new ScheduleAssignments(List.of());
    }

    public ScheduleAssignments assign(Assignment assignment) {
        if (hasConflictWith(assignment))
            throw new IllegalArgumentException("There is already a schedule assigned in that period");
        return new ScheduleAssignments(Stream.concat(assignments.stream(), Stream.of(assignment)).toList());
    }

    public Optional<Schedule> findScheduleOf(Person person, LocalDate date) {
        return assignments.stream()
                .filter(assignment -> assignment.appliesTo(person, date))
                .max(Comparator.comparing(assignment -> assignment.isAssignedDirectlyTo(person)))
                .map(Assignment::schedule);
    }

    private boolean hasConflictWith(Assignment candidate) {
        return assignments.stream().anyMatch(assignment -> assignment.conflictsWith(candidate));
    }
}
