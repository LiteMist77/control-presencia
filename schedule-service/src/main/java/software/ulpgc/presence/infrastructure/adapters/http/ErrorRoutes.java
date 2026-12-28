package software.ulpgc.presence.infrastructure.adapters.http;

import com.google.gson.JsonParseException;
import io.javalin.config.RoutesConfig;
import io.javalin.http.HttpStatus;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyAssigned;
import software.ulpgc.presence.architecture.domain.exception.ScheduleAlreadyExists;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotAssigned;
import software.ulpgc.presence.architecture.domain.exception.ScheduleNotFound;
import software.ulpgc.presence.architecture.domain.exception.TeamAlreadyExists;
import software.ulpgc.presence.architecture.domain.exception.TeamNotFound;
import software.ulpgc.presence.infrastructure.adapters.dto.ErrorJson;

import java.time.DateTimeException;

public final class ErrorRoutes {

    public void addTo(RoutesConfig routes) {
        answerWith(routes, IllegalArgumentException.class, HttpStatus.BAD_REQUEST);
        answerWith(routes, DateTimeException.class, HttpStatus.BAD_REQUEST);
        answerWith(routes, JsonParseException.class, HttpStatus.BAD_REQUEST);
        answerWith(routes, ScheduleNotFound.class, HttpStatus.NOT_FOUND);
        answerWith(routes, ScheduleNotAssigned.class, HttpStatus.NOT_FOUND);
        answerWith(routes, TeamNotFound.class, HttpStatus.NOT_FOUND);
        answerWith(routes, ScheduleAlreadyExists.class, HttpStatus.CONFLICT);
        answerWith(routes, TeamAlreadyExists.class, HttpStatus.CONFLICT);
        answerWith(routes, ScheduleAlreadyAssigned.class, HttpStatus.CONFLICT);
    }

    private <E extends Exception> void answerWith(RoutesConfig routes, Class<E> type, HttpStatus status) {
        routes.exception(type, (exception, context) -> context.status(status).json(new ErrorJson(exception.getMessage())));
    }
}
