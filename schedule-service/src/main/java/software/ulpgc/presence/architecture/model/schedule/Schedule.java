package software.ulpgc.presence.architecture.model.schedule;

import java.time.LocalDate;

public record Schedule(String name, WorkPattern pattern) {

    public Schedule {
        if (name.isBlank()) throw new IllegalArgumentException("A schedule needs a name");
    }

    public Workday workdayOn(LocalDate date) {
        return pattern.workdayOn(date);
    }
}
