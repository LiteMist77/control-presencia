package tests.http;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.ulpgc.presence.Assembly;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleApiTest {
    private static final String Office = """
            {"name":"Office","pattern":{"type":"Continuous","workingDays":["MONDAY","FRIDAY"],"slots":[{"start":"08:00","end":"15:00"}],"specialDays":[{"date":"2027-01-08","slots":[]}]}}""";
    private static final String Restaurant = """
            {"name":"Restaurant","pattern":{"type":"Split","workingDays":["SUNDAY"],"slots":[{"start":"12:00","end":"16:00"},{"start":"20:00","end":"00:00"}]}}""";
    private static final String Hospital = """
            {"name":"Hospital","pattern":{"type":"RotatingShift","firstDay":"2027-01-04","cycle":[[{"start":"07:00","end":"15:00"}],[{"start":"23:00","end":"07:00"}],[]]}}""";
    private static final String OnCall = """
            {"name":"On call","pattern":{"type":"OnCall","dates":["2027-01-05"],"slots":[{"start":"09:00","end":"09:00"}]}}""";

    private final HttpClient client = HttpClient.newHttpClient();
    private Javalin server;

    @BeforeEach
    void startServer() {
        server = Assembly.createServer().start(0);
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void every_type_of_schedule_is_shown_as_it_was_defined() throws Exception {
        for (String schedule : List.of(Office, Restaurant, Hospital, OnCall))
            assertEquals(201, post("/api/schedules", schedule).statusCode());

        assertEquals("[" + String.join(",", Hospital, Office, OnCall, Restaurant) + "]", get("/api/schedules").body());
    }

    @Test
    void a_person_works_what_the_assigned_schedule_says() throws Exception {
        post("/api/schedules", Office);
        assertEquals(204, assign("/api/people/ada", "Office").statusCode());

        assertEquals("""
                {"date":"2027-01-04","dayOff":false,"slots":[{"start":"08:00","end":"15:00"}],"expectedMinutes":420}""", workdayOf("ada", "2027-01-04").body());
        assertEquals("""
                {"date":"2027-01-08","dayOff":true,"slots":[],"expectedMinutes":0}""", workdayOf("ada", "2027-01-08").body());
    }

    @Test
    void a_rotation_is_assigned_to_a_whole_team_at_once() throws Exception {
        post("/api/schedules", Hospital);
        assertEquals(201, post("/api/teams", "{\"name\": \"Nurses\", \"members\": [\"ada\", \"alan\"]}").statusCode());
        assertEquals(204, assign("/api/teams/Nurses", "Hospital").statusCode());

        assertEquals(workdayOf("ada", "2027-01-05").body(), workdayOf("alan", "2027-01-05").body());
        assertEquals(404, workdayOf("eve", "2027-01-05").statusCode());
    }

    @Test
    void explains_what_cannot_be_done() throws Exception {
        assertEquals(404, assign("/api/people/ada", "Office").statusCode());
        assertEquals(404, assign("/api/teams/Nobody", "Office").statusCode());
        post("/api/schedules", Office);
        assertEquals(409, post("/api/schedules", Office).statusCode());
        assign("/api/people/ada", "Office");
        assertEquals(409, assign("/api/people/ada", "Office").statusCode());
        assertEquals(400, workdayOf("ada", "tomorrow").statusCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", "null", "{}", "[]", "{ not json",
            "{\"name\": \"Office\"}",
            "{\"name\": \"Office\", \"pattern\": {}}",
            "{\"name\": \"Office\", \"pattern\": {\"type\": \"Unknown\"}}",
            "{\"name\": \"Office\", \"pattern\": {\"type\": \"Continuous\", \"workingDays\": [\"FUNDAY\"], \"slots\": [{\"start\": \"08:00\", \"end\": \"15:00\"}]}}",
            "{\"name\": \"Office\", \"pattern\": {\"type\": \"Continuous\", \"workingDays\": [\"MONDAY\"], \"slots\": []}}",
            "{\"name\": \"Office\", \"pattern\": {\"type\": \"Continuous\", \"workingDays\": [\"MONDAY\"], \"slots\": [{\"start\": \"8\", \"end\": \"15:00\"}]}}"
    })
    void rejects_incomplete_or_malformed_schedules(String body) throws Exception {
        assertEquals(400, post("/api/schedules", body).statusCode());
    }

    private HttpResponse<String> assign(String assigneePath, String schedule) throws Exception {
        String body = "{\"schedule\": \"" + schedule + "\", \"firstDay\": \"2027-01-01\", \"lastDay\": \"2027-01-31\"}";
        return post(assigneePath + "/assignments", body);
    }

    private HttpResponse<String> workdayOf(String person, String date) throws Exception {
        return get("/api/people/" + person + "/workday?date=" + date);
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return send(HttpRequest.newBuilder(uriOf(path)).POST(HttpRequest.BodyPublishers.ofString(body)).build());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send(HttpRequest.newBuilder(uriOf(path)).build());
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uriOf(String path) {
        return URI.create("http://localhost:" + server.port() + path);
    }
}
