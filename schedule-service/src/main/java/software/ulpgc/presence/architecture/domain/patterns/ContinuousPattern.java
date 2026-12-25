package software.ulpgc.presence.architecture.domain.patterns;

import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

public record ContinuousPattern(Set<DayOfWeek> workingDays, TimeSlot slot) implements WorkPattern {

    public ContinuousPattern {
        workingDays = Set.copyOf(workingDays);
    }

    @Override
    public Workday workdayOn(LocalDate date) {
        return workingDays.contains(date.getDayOfWeek()) ? Workday.withSlots(slot) : Workday.DayOff;
    }
}
