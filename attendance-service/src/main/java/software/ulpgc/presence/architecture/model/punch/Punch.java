package software.ulpgc.presence.architecture.model.punch;

import java.time.Instant;

public record Punch(String personId, PunchType type, Instant at, PunchOrigin origin) {

    public Punch {
        if (personId.isBlank()) throw new IllegalArgumentException("A punch needs a person");
    }

    public boolean isEntry() {
        return type == PunchType.Entry;
    }
}
