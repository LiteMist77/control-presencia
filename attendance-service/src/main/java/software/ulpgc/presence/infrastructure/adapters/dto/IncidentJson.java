package software.ulpgc.presence.infrastructure.adapters.dto;

import software.ulpgc.presence.architecture.model.incident.IncidentType;

public record IncidentJson(String personId, String date, IncidentType type, String description, String registeredAt) {
}
