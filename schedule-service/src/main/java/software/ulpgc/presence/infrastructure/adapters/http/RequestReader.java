package software.ulpgc.presence.infrastructure.adapters.http;

import io.javalin.http.Context;
import software.ulpgc.presence.architecture.model.assignment.Assignee;
import software.ulpgc.presence.architecture.model.assignment.Period;
import software.ulpgc.presence.architecture.model.assignment.Person;
import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.operations.AssignScheduleOperation;
import software.ulpgc.presence.architecture.operations.DefineScheduleOperation;
import software.ulpgc.presence.infrastructure.adapters.deserializer.PatternJsonDeserializer;
import software.ulpgc.presence.infrastructure.adapters.dto.AssignmentJson;
import software.ulpgc.presence.infrastructure.adapters.dto.ScheduleJson;
import software.ulpgc.presence.infrastructure.adapters.dto.TeamJson;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static software.ulpgc.presence.infrastructure.adapters.deserializer.RequiredField.require;
import static software.ulpgc.presence.infrastructure.adapters.deserializer.RequiredField.requireList;

public final class RequestReader {
    private static final Set<String> EmptyBodies = Set.of("", "null");

    private final PatternJsonDeserializer patternDeserializer;

    public RequestReader(PatternJsonDeserializer patternDeserializer) {
        this.patternDeserializer = patternDeserializer;
    }

    public DefineScheduleOperation.Input readDefineSchedule(Context context) {
        ScheduleJson body = readBody(context, ScheduleJson.class);
        return new DefineScheduleOperation.Input(
                require(body.name(), "name").strip(),
                patternDeserializer.deserialize(require(body.pattern(), "pattern"))
        );
    }

    public Team readTeam(Context context) {
        TeamJson body = readBody(context, TeamJson.class);
        Set<Person> members = requireList(body.members(), "members").stream().map(Person::new).collect(Collectors.toSet());
        return new Team(require(body.name(), "name").strip(), members);
    }

    public AssignScheduleOperation.Input readAssignment(Context context, Assignee assignee) {
        AssignmentJson body = readBody(context, AssignmentJson.class);
        return new AssignScheduleOperation.Input(
                assignee,
                require(body.schedule(), "schedule").strip(),
                Period.between(require(body.firstDay(), "firstDay"), require(body.lastDay(), "lastDay"))
        );
    }

    public Person readPerson(Context context) {
        return new Person(context.pathParam("id"));
    }

    public String readTeamName(Context context) {
        return context.pathParam("name");
    }

    public LocalDate readDate(Context context) {
        return LocalDate.parse(require(context.queryParam("date"), "date"));
    }

    private <T> T readBody(Context context, Class<T> type) {
        if (EmptyBodies.contains(context.body().strip())) throw new IllegalArgumentException("The body is missing");
        return context.bodyAsClass(type);
    }
}
