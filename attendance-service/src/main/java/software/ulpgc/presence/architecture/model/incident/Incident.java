package software.ulpgc.presence.architecture.model.incident;

import java.time.Instant;
import java.time.LocalDate;

public record Incident(String personId, LocalDate date, IncidentType type, String description, Instant registeredAt) {
    private static final int MaxDescriptionLength = 200;

    public Incident {
        if (personId.isBlank()) throw new IllegalArgumentException("An incident needs a person");
        if (description.length() > MaxDescriptionLength)
            throw new IllegalArgumentException("A description has " + MaxDescriptionLength + " characters at most");
    }

    public boolean justifiesAbsence() {
        return type.justifiesAbsence();
    }
}
