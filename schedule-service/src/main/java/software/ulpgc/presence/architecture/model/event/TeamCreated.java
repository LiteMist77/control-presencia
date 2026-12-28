package software.ulpgc.presence.architecture.model.event;

import software.ulpgc.presence.architecture.model.assignment.Team;

import java.time.Instant;

public record TeamCreated(Instant occurredAt, Team team) implements ScheduleEvent {
}
