package software.ulpgc.presence.architecture.model.report;

import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record ExpectedWorkday(LocalDate date, TimeRange calendarDay, List<TimeRange> slots) {
    private static final Duration EarlyEntryMargin = Duration.ofHours(1);

    public ExpectedWorkday {
        slots = slots.stream().sorted(Comparator.comparing(TimeRange::start)).toList();
    }

    public boolean isDayOff() {
        return slots.isEmpty();
    }

    public Duration expectedTime() {
        return slots.stream().map(TimeRange::duration).reduce(Duration.ZERO, Duration::plus);
    }

    public TimeRange workingPeriod() {
        return isDayOff() ? calendarDay : new TimeRange(slots.getFirst().start(), slots.getLast().end());
    }

    public TimeRange entryPeriod() {
        return isDayOff() ? calendarDay : workingPeriod().startingEarlier(EarlyEntryMargin);
    }

    public List<TimeRange> slotsEndedBy(Instant instant) {
        return slots.stream().filter(slot -> !slot.end().isAfter(instant)).toList();
    }
}
