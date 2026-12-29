package software.ulpgc.presence.architecture.domain.rules;

import java.time.Duration;

public record Tolerance(Duration onArrival, Duration onExit) {
    public static final Tolerance Standard = new Tolerance(Duration.ofMinutes(10), Duration.ofHours(1));
}
