package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Duration;
import java.util.List;

public interface DeviationRule {
    Duration measure(TimeRange slot, List<TimeRange> staysInSlot);

    default Duration measureAll(List<TimeRange> slots, List<TimeRange> stays) {
        return slots.stream()
                .map(slot -> measure(slot, stays.stream().filter(slot::overlapsWith).toList()))
                .reduce(Duration.ZERO, Duration::plus);
    }
}
