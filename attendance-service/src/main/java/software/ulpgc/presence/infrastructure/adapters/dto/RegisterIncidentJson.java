package software.ulpgc.presence.infrastructure.adapters.dto;

import software.ulpgc.presence.architecture.model.incident.IncidentType;

public record RegisterIncidentJson(String date, IncidentType type, String description) {
}
