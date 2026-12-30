package software.ulpgc.presence.architecture.model.report;

import software.ulpgc.presence.architecture.model.incident.Incident;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public record DayReport(
        String personId,
        LocalDate date,
        DayStatus status,
        Duration expectedTime,
        Duration workedTime,
        Duration delay,
        Duration earlyDeparture,
        List<Incident> incidents
) {

    public Duration balance() {
        return workedTime.minus(expectedTime);
    }

    public DayReport withIncidents(List<Incident> incidents) {
        return isJustifiedBy(incidents)
                ? copyWith(DayStatus.Justified, Duration.ZERO, incidents)
                : copyWith(status, expectedTime, incidents);
    }

    private boolean isJustifiedBy(List<Incident> incidents) {
        return status.isWithoutPunches() && incidents.stream().anyMatch(Incident::justifiesAbsence);
    }

    private DayReport copyWith(DayStatus status, Duration expectedTime, List<Incident> incidents) {
        return new DayReport(personId, date, status, expectedTime, workedTime, delay, earlyDeparture, incidents);
    }
}
