package software.ulpgc.presence.infrastructure.adapters.serializer;

import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.infrastructure.adapters.dto.DayReportJson;
import software.ulpgc.presence.infrastructure.adapters.dto.IncidentJson;
import software.ulpgc.presence.infrastructure.adapters.dto.PunchJson;

public final class AttendanceJsonMapper {

    public PunchJson toPunchJson(Punch punch) {
        return new PunchJson(punch.personId(), punch.type(), punch.at().toString(), punch.origin());
    }

    public IncidentJson toIncidentJson(Incident incident) {
        return new IncidentJson(
                incident.personId(),
                incident.date().toString(),
                incident.type(),
                incident.description(),
                incident.registeredAt().toString()
        );
    }

    public DayReportJson toReportJson(DayReport report) {
        return new DayReportJson(
                report.personId(),
                report.date().toString(),
                report.status(),
                report.expectedTime().toMinutes(),
                report.workedTime().toMinutes(),
                report.balance().toMinutes(),
                report.delay().toMinutes(),
                report.earlyDeparture().toMinutes(),
                report.incidents().stream().map(this::toIncidentJson).toList()
        );
    }
}
