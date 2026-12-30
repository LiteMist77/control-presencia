package software.ulpgc.presence.infrastructure.adapters.http;

import software.ulpgc.presence.architecture.operations.FindDayReportOperation;
import software.ulpgc.presence.architecture.operations.FindPeriodReportOperation;
import software.ulpgc.presence.architecture.operations.ListIncidentsOperation;
import software.ulpgc.presence.architecture.operations.ListPunchesOperation;
import software.ulpgc.presence.architecture.operations.RecordPunchOperation;
import software.ulpgc.presence.architecture.operations.RegisterIncidentOperation;

public record AttendanceOperations(
        RecordPunchOperation recordPunch,
        ListPunchesOperation listPunches,
        FindDayReportOperation findDayReport,
        FindPeriodReportOperation findPeriodReport,
        RegisterIncidentOperation registerIncident,
        ListIncidentsOperation listIncidents
) {
}
