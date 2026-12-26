package software.ulpgc.presence.architecture.model.assignment;

import java.time.LocalDate;

public record Period(LocalDate firstDay, LocalDate lastDay) {

    public Period {
        if (lastDay.isBefore(firstDay)) throw new IllegalArgumentException("A period cannot end before it starts");
    }

    public static Period between(String firstDay, String lastDay) {
        return new Period(LocalDate.parse(firstDay), LocalDate.parse(lastDay));
    }

    public boolean includes(LocalDate date) {
        return !date.isBefore(firstDay) && !date.isAfter(lastDay);
    }

    public boolean overlapsWith(Period other) {
        return includes(other.firstDay) || other.includes(firstDay);
    }
}
