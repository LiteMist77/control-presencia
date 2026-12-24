package software.ulpgc.presence.architecture.model.schedule;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public record Workday(List<TimeSlot> slots) {
    public static final Workday DayOff = new Workday(List.of());

    public Workday {
        slots = sortByStart(slots);
        if (hasOverlaps(slots)) throw new IllegalArgumentException("The slots of a workday cannot overlap: " + slots);
    }

    public static Workday withSlots(TimeSlot... slots) {
        return new Workday(List.of(slots));
    }

    public Duration expectedWorkingTime() {
        return slots.stream()
                .map(TimeSlot::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }

    public boolean isDayOff() {
        return slots.isEmpty();
    }

    private static List<TimeSlot> sortByStart(List<TimeSlot> slots) {
        return slots.stream()
                .sorted(Comparator.comparing(TimeSlot::start))
                .toList();
    }

    private static boolean hasOverlaps(List<TimeSlot> sortedSlots) {
        return IntStream.range(1, sortedSlots.size())
                .anyMatch(index -> sortedSlots.get(index - 1).overlapsWith(sortedSlots.get(index)));
    }
}
