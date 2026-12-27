package software.ulpgc.presence.architecture.model.event;

import software.ulpgc.presence.architecture.model.assignment.Assignee;
import software.ulpgc.presence.architecture.model.assignment.Period;

import java.time.Instant;

public record ScheduleAssigned(
        Instant occurredAt,
        Assignee assignee,
        String scheduleName,
        Period period
) implements ScheduleEvent {
}
