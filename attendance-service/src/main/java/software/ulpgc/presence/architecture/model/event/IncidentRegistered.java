package software.ulpgc.presence.architecture.model.event;

import software.ulpgc.presence.architecture.model.incident.Incident;

import java.time.Instant;

public record IncidentRegistered(Instant occurredAt, Incident incident) implements AttendanceEvent {
}
