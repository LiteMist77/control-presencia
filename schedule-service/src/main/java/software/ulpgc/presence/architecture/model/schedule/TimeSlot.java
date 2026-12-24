package software.ulpgc.presence.architecture.model.schedule;

import java.time.Duration;
import java.time.LocalTime;

public record TimeSlot(LocalTime start, LocalTime end) {
    private static final Duration OneDay = Duration.ofDays(1);

    public static TimeSlot between(String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end));
    }

    public Duration duration() {
        Duration difference = Duration.between(start, end);
        return endsNextDay() ? difference.plus(OneDay) : difference;
    }

    public boolean endsNextDay() {
        return !end.isAfter(start);
    }

    public boolean overlapsWith(TimeSlot other) {
        return startsBeforeTheEndOf(other) && other.startsBeforeTheEndOf(this);
    }

    private boolean startsBeforeTheEndOf(TimeSlot other) {
        return other.endsNextDay() || start.isBefore(other.end);
    }
}
