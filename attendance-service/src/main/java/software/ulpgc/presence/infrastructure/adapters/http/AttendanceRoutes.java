package software.ulpgc.presence.infrastructure.adapters.http;

import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.report.DayReport;
import software.ulpgc.presence.infrastructure.adapters.serializer.AttendanceJsonMapper;

import java.util.List;

public final class AttendanceRoutes {
    private static final String PersonPath = "/api/people/{id}";

    private final AttendanceOperations operations;
    private final RequestReader reader;
    private final AttendanceJsonMapper mapper;

    public AttendanceRoutes(AttendanceOperations operations, RequestReader reader, AttendanceJsonMapper mapper) {
        this.operations = operations;
        this.reader = reader;
        this.mapper = mapper;
    }

    public void addTo(RoutesConfig routes) {
        routes.post(PersonPath + "/punches", this::recordPunch);
        routes.get(PersonPath + "/punches", this::listPunches);
        routes.get(PersonPath + "/report", this::showDayReport);
        routes.get(PersonPath + "/reports", this::showPeriodReport);
        routes.post(PersonPath + "/incidents", this::registerIncident);
        routes.get(PersonPath + "/incidents", this::listIncidents);
    }

    private void recordPunch(Context context) {
        Punch punch = operations.recordPunch().execute(reader.readRecordPunch(context));
        context.status(HttpStatus.CREATED).json(mapper.toPunchJson(punch));
    }

    private void listPunches(Context context) {
        List<Punch> punches = operations.listPunches().execute(reader.readPersonAndPeriod(context));
        context.json(punches.stream().map(mapper::toPunchJson).toList());
    }

    private void showDayReport(Context context) {
        DayReport report = operations.findDayReport().execute(reader.readPersonAndDate(context));
        context.json(mapper.toReportJson(report));
    }

    private void showPeriodReport(Context context) {
        List<DayReport> reports = operations.findPeriodReport().execute(reader.readPersonAndPeriod(context));
        context.json(reports.stream().map(mapper::toReportJson).toList());
    }

    private void registerIncident(Context context) {
        Incident incident = operations.registerIncident().execute(reader.readRegisterIncident(context));
        context.status(HttpStatus.CREATED).json(mapper.toIncidentJson(incident));
    }

    private void listIncidents(Context context) {
        List<Incident> incidents = operations.listIncidents().execute(reader.readPersonAndPeriod(context));
        context.json(incidents.stream().map(mapper::toIncidentJson).toList());
    }
}
