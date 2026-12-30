package software.ulpgc.presence.infrastructure.adapters.directory;

import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.ports.directory.ExpectedWorkdays;
import software.ulpgc.presence.infrastructure.adapters.deserializer.ExpectedWorkdayDeserializer;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_OK;

public final class HttpExpectedWorkdays implements ExpectedWorkdays {
    private static final Duration Timeout = Duration.ofSeconds(3);

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Timeout).build();
    private final String scheduleServiceAddress;
    private final ExpectedWorkdayDeserializer deserializer;

    public HttpExpectedWorkdays(String scheduleServiceAddress, ExpectedWorkdayDeserializer deserializer) {
        this.scheduleServiceAddress = scheduleServiceAddress;
        this.deserializer = deserializer;
    }

    @Override
    public Optional<ExpectedWorkday> findWorkdayOf(String personId, LocalDate date) {
        HttpResponse<String> response = ask(createRequest(personId, date));
        return switch (response.statusCode()) {
            case HTTP_OK -> Optional.of(deserializer.deserialize(response.body()));
            case HTTP_NOT_FOUND -> Optional.empty();
            default -> throw new ScheduleServiceUnavailable(new IOException("Unexpected answer: " + response.statusCode()));
        };
    }

    private HttpRequest createRequest(String personId, LocalDate date) {
        String person = URLEncoder.encode(personId, StandardCharsets.UTF_8).replace("+", "%20");
        URI address = URI.create(scheduleServiceAddress + "/api/people/" + person + "/workday?date=" + date);
        return HttpRequest.newBuilder(address).timeout(Timeout).build();
    }

    private HttpResponse<String> ask(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException noAnswer) {
            throw new ScheduleServiceUnavailable(noAnswer);
        } catch (InterruptedException interruption) {
            Thread.currentThread().interrupt();
            throw new ScheduleServiceUnavailable(interruption);
        }
    }
}
