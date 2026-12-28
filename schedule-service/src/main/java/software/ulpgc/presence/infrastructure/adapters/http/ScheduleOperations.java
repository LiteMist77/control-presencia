package software.ulpgc.presence.infrastructure.adapters.http;

import software.ulpgc.presence.architecture.operations.AssignScheduleOperation;
import software.ulpgc.presence.architecture.operations.CreateTeamOperation;
import software.ulpgc.presence.architecture.operations.DefineScheduleOperation;
import software.ulpgc.presence.architecture.operations.FindExpectedWorkdayOperation;
import software.ulpgc.presence.architecture.operations.FindTeamOperation;
import software.ulpgc.presence.architecture.operations.ListSchedulesOperation;
import software.ulpgc.presence.architecture.operations.ListTeamsOperation;

public record ScheduleOperations(
        DefineScheduleOperation defineSchedule,
        ListSchedulesOperation listSchedules,
        CreateTeamOperation createTeam,
        FindTeamOperation findTeam,
        ListTeamsOperation listTeams,
        AssignScheduleOperation assignSchedule,
        FindExpectedWorkdayOperation findExpectedWorkday
) {
}
