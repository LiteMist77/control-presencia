package software.ulpgc.presence.architecture.model.schedule;

import java.time.LocalDate;

public interface WorkPattern {
    Workday workdayOn(LocalDate date);
}
