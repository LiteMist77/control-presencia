package software.ulpgc.presence.architecture.model.time;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.stream.Stream;

public record Period(LocalDate firstDay, LocalDate lastDay) {
    private static final int MaxDays = 366;

    public Period {
        if (lastDay.isBefore(firstDay)) throw new IllegalArgumentException("A period cannot end before it starts");
        if (!lastDay.isBefore(firstDay.plusDays(MaxDays))) throw new IllegalArgumentException("A period lasts a year at most");
    }

    public static Period ofOneDay(LocalDate day) {
        return new Period(day, day);
    }

    public Stream<LocalDate> days() {
        return firstDay.datesUntil(lastDay.plusDays(1));
    }

    public boolean includes(LocalDate date) {
        return !date.isBefore(firstDay) && !date.isAfter(lastDay);
    }

    public TimeRange toTimeRange(ZoneId zone) {
        return new TimeRange(
                firstDay.atStartOfDay(zone).toInstant(),
                lastDay.plusDays(1).atStartOfDay(zone).toInstant()
        );
    }
}
