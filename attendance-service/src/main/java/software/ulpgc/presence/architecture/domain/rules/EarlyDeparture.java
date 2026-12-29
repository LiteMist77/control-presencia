package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Duration;
import java.util.List;

public final class EarlyDeparture implements DeviationRule {

    @Override
    public Duration measure(TimeRange slot, List<TimeRange> staysInSlot) {
        if (staysInSlot.isEmpty()) return Duration.ZERO;
        Duration missingTime = Duration.between(staysInSlot.getLast().end(), slot.end());
        return missingTime.isPositive() ? missingTime : Duration.ZERO;
    }
}
