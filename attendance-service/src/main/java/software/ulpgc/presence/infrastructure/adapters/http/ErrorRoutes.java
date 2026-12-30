package software.ulpgc.presence.infrastructure.adapters.http;

import com.google.gson.JsonParseException;
import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.presence.architecture.domain.exception.AlreadyInside;
import software.ulpgc.presence.architecture.domain.exception.AttendanceRuleViolation;
import software.ulpgc.presence.architecture.domain.exception.NotInside;
import software.ulpgc.presence.architecture.domain.exception.WorkdayNotFound;
import software.ulpgc.presence.infrastructure.adapters.directory.ScheduleServiceUnavailable;
import software.ulpgc.presence.infrastructure.adapters.dto.ErrorJson;

import java.time.DateTimeException;

public final class ErrorRoutes {

    public void addTo(RoutesConfig routes) {
        routes.exception(IllegalArgumentException.class, (error, context) -> answer(context, HttpStatus.BAD_REQUEST, error));
        routes.exception(DateTimeException.class, (error, context) -> answer(context, HttpStatus.BAD_REQUEST, error));
        routes.exception(JsonParseException.class, (error, context) -> answer(context, HttpStatus.BAD_REQUEST, error));
        routes.exception(AttendanceRuleViolation.class, (violation, context) -> answer(context, statusOf(violation), violation));
        routes.exception(ScheduleServiceUnavailable.class, (error, context) -> answer(context, HttpStatus.SERVICE_UNAVAILABLE, error));
    }

    private HttpStatus statusOf(AttendanceRuleViolation violation) {
        return switch (violation) {
            case WorkdayNotFound workdayNotFound -> HttpStatus.NOT_FOUND;
            case AlreadyInside alreadyInside -> HttpStatus.CONFLICT;
            case NotInside notInside -> HttpStatus.CONFLICT;
        };
    }

    private void answer(Context context, HttpStatus status, Exception error) {
        context.status(status).json(new ErrorJson(error.getMessage()));
    }
}
