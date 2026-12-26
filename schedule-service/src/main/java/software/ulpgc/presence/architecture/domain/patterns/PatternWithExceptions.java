package software.ulpgc.presence.architecture.domain.patterns;

import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public record PatternWithExceptions(WorkPattern usualPattern, Map<LocalDate, Workday> exceptions) implements WorkPattern {

    public PatternWithExceptions {
        exceptions = Map.copyOf(exceptions);
    }

    public static PatternWithExceptions closedOnHolidays(WorkPattern usualPattern, Set<LocalDate> holidays) {
        return new PatternWithExceptions(
                usualPattern,
                holidays.stream().collect(Collectors.toMap(holiday -> holiday, holiday -> Workday.DayOff))
        );
    }

    @Override
    public Workday workdayOn(LocalDate date) {
        return exceptions.containsKey(date) ? exceptions.get(date) : usualPattern.workdayOn(date);
    }
}
