package software.ulpgc.presence.infrastructure.adapters.dto;

import software.ulpgc.presence.architecture.model.report.DayStatus;

import java.util.List;

public record DayReportJson(
        String personId,
        String date,
        DayStatus status,
        long expectedMinutes,
        long workedMinutes,
        long balanceMinutes,
        long delayMinutes,
        long earlyDepartureMinutes,
        List<IncidentJson> incidents
) {
}
