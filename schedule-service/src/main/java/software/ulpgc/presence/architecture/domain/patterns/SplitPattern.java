package software.ulpgc.presence.architecture.domain.patterns;

import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

public record SplitPattern(Set<DayOfWeek> workingDays, TimeSlot firstSlot, TimeSlot secondSlot) implements WorkPattern {

    public SplitPattern {
        workingDays = Set.copyOf(workingDays);
        if (!hasBreakBetween(firstSlot, secondSlot))
            throw new IllegalArgumentException("A split schedule needs a break between its two slots");
    }

    @Override
    public Workday workdayOn(LocalDate date) {
        return workingDays.contains(date.getDayOfWeek()) ? Workday.withSlots(firstSlot, secondSlot) : Workday.DayOff;
    }

    private static boolean hasBreakBetween(TimeSlot first, TimeSlot second) {
        return !first.endsNextDay() && first.end().isBefore(second.start());
    }
}
