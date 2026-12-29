package software.ulpgc.presence.architecture.model.event;

import software.ulpgc.presence.architecture.model.punch.Punch;

import java.time.Instant;

public record PunchRecorded(Instant occurredAt, Punch punch) implements AttendanceEvent {
}
