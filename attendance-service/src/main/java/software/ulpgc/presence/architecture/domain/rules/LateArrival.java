package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Duration;
import java.util.List;

public final class LateArrival implements DeviationRule {
    private final Tolerance tolerance;

    public LateArrival(Tolerance tolerance) {
        this.tolerance = tolerance;
    }

    @Override
    public Duration measure(TimeRange slot, List<TimeRange> staysInSlot) {
        if (staysInSlot.isEmpty()) return Duration.ZERO;
        Duration delay = Duration.between(slot.start(), staysInSlot.getFirst().start());
        return delay.compareTo(tolerance.onArrival()) > 0 ? delay : Duration.ZERO;
    }
}
