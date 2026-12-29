package software.ulpgc.presence.architecture.model.event;

import software.ulpgc.presence.architecture.model.punch.Punch;

import java.time.Instant;

public record PunchRejected(Instant occurredAt, Punch punch, String reason) implements AttendanceEvent {
}
