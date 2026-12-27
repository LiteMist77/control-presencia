package software.ulpgc.presence.architecture.model.event;

import software.ulpgc.presence.architecture.model.schedule.Schedule;

import java.time.Instant;

public record ScheduleDefined(Instant occurredAt, Schedule schedule) implements ScheduleEvent {
}
