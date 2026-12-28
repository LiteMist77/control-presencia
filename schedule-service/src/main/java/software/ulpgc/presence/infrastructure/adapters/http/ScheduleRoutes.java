package software.ulpgc.presence.infrastructure.adapters.http;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.presence.architecture.model.assignment.Assignee;
import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.Workday;
import software.ulpgc.presence.architecture.operations.FindExpectedWorkdayOperation;
import software.ulpgc.presence.infrastructure.adapters.serializer.ScheduleJsonMapper;

import java.time.LocalDate;
import java.util.List;

public final class ScheduleRoutes {
    private static final Void NoInput = null;

    private final ScheduleOperations operations;
    private final RequestReader reader;
    private final ScheduleJsonMapper mapper;

    public ScheduleRoutes(ScheduleOperations operations, RequestReader reader, ScheduleJsonMapper mapper) {
        this.operations = operations;
        this.reader = reader;
        this.mapper = mapper;
    }

    public void addTo(RoutesConfig routes) {
        routes.post("/api/schedules", this::defineSchedule);
        routes.get("/api/schedules", this::listSchedules);
        routes.post("/api/teams", this::createTeam);
        routes.get("/api/teams", this::listTeams);
        routes.post("/api/teams/{name}/assignments", this::assignScheduleToTeam);
        routes.post("/api/people/{id}/assignments", this::assignScheduleToPerson);
        routes.get("/api/people/{id}/workday", this::showExpectedWorkday);
    }

    private void defineSchedule(Context context) {
        Schedule schedule = operations.defineSchedule().execute(reader.readDefineSchedule(context));
        context.status(HttpStatus.CREATED).json(mapper.toScheduleJson(schedule));
    }

    private void listSchedules(Context context) {
        List<Schedule> schedules = operations.listSchedules().execute(NoInput);
        context.json(schedules.stream().map(mapper::toScheduleJson).toList());
    }

    private void createTeam(Context context) {
        Team team = operations.createTeam().execute(reader.readTeam(context));
        context.status(HttpStatus.CREATED).json(mapper.toTeamJson(team));
    }

    private void listTeams(Context context) {
        List<Team> teams = operations.listTeams().execute(NoInput);
        context.json(teams.stream().map(mapper::toTeamJson).toList());
    }

    private void assignScheduleToTeam(Context context) {
        assignScheduleTo(operations.findTeam().execute(reader.readTeamName(context)), context);
    }

    private void assignScheduleToPerson(Context context) {
        assignScheduleTo(reader.readPerson(context), context);
    }

    private void assignScheduleTo(Assignee assignee, Context context) {
        operations.assignSchedule().execute(reader.readAssignment(context, assignee));
        context.status(HttpStatus.NO_CONTENT);
    }

    private void showExpectedWorkday(Context context) {
        LocalDate date = reader.readDate(context);
        Workday workday = operations.findExpectedWorkday()
                .execute(new FindExpectedWorkdayOperation.Input(reader.readPerson(context), date));
        context.json(mapper.toWorkdayJson(date, workday));
    }
}
