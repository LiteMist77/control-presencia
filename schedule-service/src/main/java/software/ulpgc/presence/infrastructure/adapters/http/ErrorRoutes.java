package software.ulpgc.presence.infrastructure.adapters.http;

import com.google.gson.JsonParseException;
import io.javalin.config.RoutesConfig;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyAssigned;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyExists;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotAssigned;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotFound;
import software.ulpgc.presence.architecture.domain.exception.ScheduleRuleViolation;
import software.ulpgc.presence.architecture.domain.exception.TeamAlreadyExists;
import software.ulpgc.presence.architecture.domain.exception.TeamNotFound;
import software.ulpgc.presence.infrastructure.adapters.dto.ErrorJson;

import java.time.DateTimeException;

public final class ErrorRoutes {

    public void addTo(RoutesConfig routes) {
        routes.exception(IllegalArgumentException.class, (error, context) -> answer(context, HttpStatus.BAD_REQUEST, error));
        routes.exception(DateTimeException.class, (error, context) -> answer(context, HttpStatus.BAD_REQUEST, error));
        routes.exception(JsonParseException.class, (error, context) -> answer(context, HttpStatus.BAD_REQUEST, error));
        routes.exception(ScheduleRuleViolation.class, (violation, context) -> answer(context, statusOf(violation), violation));
    }

    private HttpStatus statusOf(ScheduleRuleViolation violation) {
        return switch (violation) {
            case ScheduleNotFound scheduleNotFound -> HttpStatus.NOT_FOUND;
            case ScheduleNotAssigned scheduleNotAssigned -> HttpStatus.NOT_FOUND;
            case TeamNotFound teamNotFound -> HttpStatus.NOT_FOUND;
            case ScheduleAlreadyExists scheduleAlreadyExists -> HttpStatus.CONFLICT;
            case ScheduleAlreadyAssigned scheduleAlreadyAssigned -> HttpStatus.CONFLICT;
            case TeamAlreadyExists teamAlreadyExists -> HttpStatus.CONFLICT;
        };
    }

    private void answer(Context context, HttpStatus status, Exception error) {
        context.status(status).json(new ErrorJson(error.getMessage()));
    }
}
