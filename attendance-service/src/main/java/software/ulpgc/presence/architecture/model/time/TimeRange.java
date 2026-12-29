package software.ulpgc.presence.architecture.model.time;

import java.time.Duration;
import java.time.Instant;

public record TimeRange(Instant start, Instant end) {

    public TimeRange {
        if (end.isBefore(start)) throw new IllegalArgumentException("A time range cannot end before it starts");
    }

    public Duration duration() {
        return Duration.between(start, end);
    }

    public boolean contains(Instant instant) {
        return !instant.isBefore(start) && instant.isBefore(end);
    }

    public boolean overlapsWith(TimeRange other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    public TimeRange startingEarlier(Duration margin) {
        return new TimeRange(start.minus(margin), end);
    }

    public TimeRange endingLater(Duration margin) {
        return new TimeRange(start, end.plus(margin));
    }
}
