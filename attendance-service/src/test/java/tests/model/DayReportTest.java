package tests.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.model.incident.IncidentType;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.architecture.model.report.DayStatus;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DayReportTest {
    private static final LocalDate Monday = LocalDate.parse("2027-01-04");
    private static final Duration SevenHours = Duration.ofHours(7);

    @Test
    void a_justified_absence_owes_no_time() {
        DayReport report = reportWith(DayStatus.Absent).withIncidents(List.of(incidentOf(IncidentType.Vacation)));

        assertEquals(DayStatus.Justified, report.status());
        assertEquals(Duration.ZERO, report.balance());
    }

    @Test
    void an_incident_that_does_not_justify_only_accompanies_the_report() {
        List<Incident> incidents = List.of(incidentOf(IncidentType.Other));
        DayReport report = reportWith(DayStatus.Absent).withIncidents(incidents);

        assertEquals(DayStatus.Absent, report.status());
        assertEquals(SevenHours.negated(), report.balance());
        assertEquals(incidents, report.incidents());
    }

    @Test
    void whoever_worked_is_not_absent_although_there_is_an_incident() {
        DayReport report = reportWith(DayStatus.Finished).withIncidents(List.of(incidentOf(IncidentType.MedicalLeave)));

        assertEquals(DayStatus.Finished, report.status());
        assertEquals(SevenHours, report.expectedTime());
    }

    private DayReport reportWith(DayStatus status) {
        return new DayReport("ada", Monday, status, SevenHours, Duration.ZERO, Duration.ZERO, Duration.ZERO, List.of());
    }

    private Incident incidentOf(IncidentType type) {
        return new Incident("ada", Monday, type, "", Instant.EPOCH);
    }
}
