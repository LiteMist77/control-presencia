package software.ulpgc.presence;

import io.javalin.Javalin;
import io.javalin.json.JavalinGson;
import software.ulpgc.presence.architecture.domain.DayEvaluator;
import software.ulpgc.presence.architecture.domain.PunchGuard;
import software.ulpgc.presence.architecture.domain.rules.Tolerance;
import software.ulpgc.presence.architecture.operations.FindDayReportOperation;
import software.ulpgc.presence.architecture.operations.FindPeriodReportOperation;
import software.ulpgc.presence.architecture.operations.ListIncidentsOperation;
import software.ulpgc.presence.architecture.operations.ListPunchesOperation;
import software.ulpgc.presence.architecture.operations.RecordPunchOperation;
import software.ulpgc.presence.architecture.operations.RegisterIncidentOperation;
import software.ulpgc.presence.architecture.operations.support.DayReporter;
import software.ulpgc.presence.architecture.ports.directory.ExpectedWorkdays;
import software.ulpgc.presence.architecture.ports.event.EventPublisher;
import software.ulpgc.presence.architecture.ports.persistence.IncidentStore;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;
import software.ulpgc.presence.infrastructure.adapters.deserializer.ExpectedWorkdayDeserializer;
import software.ulpgc.presence.infrastructure.adapters.directory.HttpExpectedWorkdays;
import software.ulpgc.presence.infrastructure.adapters.event.AttendanceEventPublisher;
import software.ulpgc.presence.infrastructure.adapters.event.LoggingEventListener;
import software.ulpgc.presence.infrastructure.adapters.http.AttendanceOperations;
import software.ulpgc.presence.infrastructure.adapters.http.AttendanceRoutes;
import software.ulpgc.presence.infrastructure.adapters.http.ErrorRoutes;
import software.ulpgc.presence.infrastructure.adapters.http.RequestReader;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryIncidentStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MemoryPunchStore;
import software.ulpgc.presence.infrastructure.adapters.serializer.AttendanceJsonMapper;

import java.time.Clock;

public final class Assembly {

    private Assembly() {
    }

    public static Javalin createServer(Settings settings) {
        AttendanceRoutes attendanceRoutes = new AttendanceRoutes(
                createOperations(settings),
                new RequestReader(),
                new AttendanceJsonMapper()
        );
        return Javalin.create(config -> {
            config.startup.showJavalinBanner = false;
            config.jsonMapper(new JavalinGson());
            attendanceRoutes.addTo(config.routes);
            new ErrorRoutes().addTo(config.routes);
        });
    }

    private static AttendanceOperations createOperations(Settings settings) {
        PunchStore punches = new MemoryPunchStore();
        IncidentStore incidents = new MemoryIncidentStore();
        EventPublisher publisher = createPublisher();
        Clock clock = Clock.systemUTC();
        DayReporter reporter = new DayReporter(
                createExpectedWorkdays(settings), punches, incidents, DayEvaluator.with(Tolerance.Standard), clock
        );
        return new AttendanceOperations(
                new RecordPunchOperation(punches, new PunchGuard(), publisher, clock),
                new ListPunchesOperation(punches, settings.zone()),
                new FindDayReportOperation(reporter),
                new FindPeriodReportOperation(reporter),
                new RegisterIncidentOperation(incidents, publisher, clock),
                new ListIncidentsOperation(incidents)
        );
    }

    private static ExpectedWorkdays createExpectedWorkdays(Settings settings) {
        return new HttpExpectedWorkdays(
                settings.scheduleServiceAddress(), new ExpectedWorkdayDeserializer(settings.zone())
        );
    }

    private static EventPublisher createPublisher() {
        AttendanceEventPublisher publisher = new AttendanceEventPublisher();
        publisher.subscribe(new LoggingEventListener());
        return publisher;
    }
}
