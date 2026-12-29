package software.ulpgc.presence.architecture.model.report;

import java.time.Duration;
import java.time.LocalDate;

public record DayReport(
        String personId,
        LocalDate date,
        DayStatus status,
        Duration expectedTime,
        Duration workedTime,
        Duration delay,
        Duration earlyDeparture
) {

    public Duration balance() {
        return workedTime.minus(expectedTime);
    }
}
