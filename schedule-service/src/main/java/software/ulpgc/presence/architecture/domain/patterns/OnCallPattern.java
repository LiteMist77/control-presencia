package software.ulpgc.presence.architecture.domain.patterns;

import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.LocalDate;
import java.util.Set;

public record OnCallPattern(Set<LocalDate> dates, TimeSlot slot) implements WorkPattern {

    public OnCallPattern {
        dates = Set.copyOf(dates);
    }

    @Override
    public Workday workdayOn(LocalDate date) {
        return dates.contains(date) ? Workday.withSlots(slot) : Workday.DayOff;
    }
}
