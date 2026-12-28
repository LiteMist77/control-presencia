package software.ulpgc.presence;

import io.javalin.Javalin;
import io.javalin.json.JavalinGson;
import software.ulpgc.presence.architecture.operations.AssignScheduleOperation;
import software.ulpgc.presence.architecture.operations.CreateTeamOperation;
import software.ulpgc.presence.architecture.operations.DefineScheduleOperation;
import software.ulpgc.presence.architecture.operations.FindExpectedWorkdayOperation;
import software.ulpgc.presence.architecture.operations.FindTeamOperation;
import software.ulpgc.presence.architecture.operations.ListSchedulesOperation;
import software.ulpgc.presence.architecture.operations.ListTeamsOperation;
import software.ulpgc.presence.architecture.ports.event.EventPublisher;
import software.ulpgc.presence.architecture.ports.persistence.AssignmentStore;
import software.ulpgc.presence.architecture.ports.persistence.ScheduleStore;
import software.ulpgc.presence.architecture.ports.persistence.TeamStore;
import software.ulpgc.presence.infrastructure.adapters.deserializer.PatternJsonDeserializer;
import software.ulpgc.presence.infrastructure.adapters.event.LoggingEventListener;
import software.ulpgc.presence.infrastructure.adapters.event.ScheduleEventPublisher;
import software.ulpgc.presence.infrastructure.adapters.http.ErrorRoutes;
import software.ulpgc.presence.infrastructure.adapters.http.RequestReader;
import software.ulpgc.presence.infrastructure.adapters.http.ScheduleOperations;
import software.ulpgc.presence.infrastructure.adapters.http.ScheduleRoutes;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryAssignmentStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryScheduleStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryTeamStore;
import software.ulpgc.presence.infrastructure.adapters.serializer.ScheduleJsonMapper;

import java.time.Clock;

public final class Assembly {

    private Assembly() {
    }

    public static Javalin createServer() {
        ScheduleRoutes scheduleRoutes = new ScheduleRoutes(
                createOperations(),
                new RequestReader(new PatternJsonDeserializer()),
                new ScheduleJsonMapper()
        );
        return Javalin.create(config -> {
            config.startup.showJavalinBanner = false;
            config.jsonMapper(new JavalinGson());
            scheduleRoutes.addTo(config.routes);
            new ErrorRoutes().addTo(config.routes);
        });
    }

    private static ScheduleOperations createOperations() {
        ScheduleStore schedules = new MemoryScheduleStore();
        TeamStore teams = new MemoryTeamStore();
        AssignmentStore assignments = new MemoryAssignmentStore();
        EventPublisher publisher = createPublisher();
        Clock clock = Clock.systemUTC();
        return new ScheduleOperations(
                new DefineScheduleOperation(schedules, publisher, clock),
                new ListSchedulesOperation(schedules),
                new CreateTeamOperation(teams, publisher, clock),
                new FindTeamOperation(teams),
                new ListTeamsOperation(teams),
                new AssignScheduleOperation(schedules, assignments, publisher, clock),
                new FindExpectedWorkdayOperation(assignments)
        );
    }

    private static EventPublisher createPublisher() {
        ScheduleEventPublisher publisher = new ScheduleEventPublisher();
        publisher.subscribe(new LoggingEventListener());
        return publisher;
    }
}
