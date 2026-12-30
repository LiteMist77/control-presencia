package software.ulpgc.presence.infrastructure.adapters.http;

import io.javalin.http.Context;
import software.ulpgc.presence.architecture.model.time.Period;
import software.ulpgc.presence.architecture.operations.FindDayReportOperation;
import software.ulpgc.presence.architecture.operations.RecordPunchOperation;
import software.ulpgc.presence.architecture.operations.RegisterIncidentOperation;
import software.ulpgc.presence.architecture.operations.support.PersonPeriod;
import software.ulpgc.presence.infrastructure.adapters.dto.RecordPunchJson;
import software.ulpgc.presence.infrastructure.adapters.dto.RegisterIncidentJson;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

public final class RequestReader {
    private static final Set<String> EmptyBodies = Set.of("", "null");
    private static final String NoDescription = "";

    public RecordPunchOperation.Input readRecordPunch(Context context) {
        RecordPunchJson body = readBody(context, RecordPunchJson.class);
        return new RecordPunchOperation.Input(
                readPersonId(context),
                require(body.type(), "type"),
                require(body.origin(), "origin")
        );
    }

    public RegisterIncidentOperation.Input readRegisterIncident(Context context) {
        RegisterIncidentJson body = readBody(context, RegisterIncidentJson.class);
        return new RegisterIncidentOperation.Input(
                readPersonId(context),
                LocalDate.parse(require(body.date(), "date")),
                require(body.type(), "type"),
                Optional.ofNullable(body.description()).orElse(NoDescription).strip()
        );
    }

    public FindDayReportOperation.Input readPersonAndDate(Context context) {
        return new FindDayReportOperation.Input(readPersonId(context), readDate(context, "date"));
    }

    public PersonPeriod readPersonAndPeriod(Context context) {
        return new PersonPeriod(
                readPersonId(context),
                new Period(readDate(context, "firstDay"), readDate(context, "lastDay"))
        );
    }

    private String readPersonId(Context context) {
        return context.pathParam("id");
    }

    private LocalDate readDate(Context context, String name) {
        return LocalDate.parse(require(context.queryParam(name), name));
    }

    private <T> T readBody(Context context, Class<T> type) {
        if (EmptyBodies.contains(context.body().strip())) throw new IllegalArgumentException("The body is missing");
        return context.bodyAsClass(type);
    }

    private <T> T require(T value, String name) {
        if (value == null) throw new IllegalArgumentException("Missing or unknown field: " + name);
        return value;
    }
}
