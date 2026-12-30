package tests.http;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.ulpgc.presence.Assembly;
import software.ulpgc.presence.Settings;
import tests.directory.FakeScheduleService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceApiTest {
    private static final ZoneId Zone = ZoneId.of("Atlantic/Canary");
    private static final String Ada = "/api/people/ada";

    private final HttpClient client = HttpClient.newHttpClient();
    private final FakeScheduleService scheduleService = new FakeScheduleService();
    private final LocalDate today = LocalDate.now(Zone);
    private final Javalin server = Assembly.createServer(new Settings(0, scheduleService.address(), Zone)).start(0);

    @AfterEach
    void stopServers() {
        server.stop();
        scheduleService.stop();
    }

    @Test
    void a_person_clocks_in_and_appears_working() throws Exception {
        scheduleService.answer(200, "{'date': '" + today + "', 'slots': [{'start': '00:00', 'end': '00:00'}]}");

        assertEquals(201, post(Ada + "/punches", "{'type': 'Entry', 'origin': 'Web'}").statusCode());

        assertEquals("Working", readObject(get(Ada + "/report?date=" + today)).get("status").getAsString());
        assertEquals(1, readArray(get(Ada + "/punches?" + todayAsPeriod())).size());
        assertEquals(1, readArray(get(Ada + "/reports?" + todayAsPeriod())).size());
    }

    @Test
    void rejects_a_repeated_entry_and_an_exit_without_entry() throws Exception {
        assertEquals(409, post(Ada + "/punches", "{'type': 'Exit', 'origin': 'Web'}").statusCode());
        assertEquals(201, post(Ada + "/punches", "{'type': 'Entry', 'origin': 'Web'}").statusCode());
        assertEquals(409, post(Ada + "/punches", "{'type': 'Entry', 'origin': 'Web'}").statusCode());
    }

    @Test
    void a_medical_leave_justifies_an_absence() throws Exception {
        scheduleService.answer(200, "{'date': '2026-01-12', 'slots': [{'start': '08:00', 'end': '15:00'}]}");
        String day = Ada + "/report?date=2026-01-12";
        assertEquals("Absent", readObject(get(day)).get("status").getAsString());

        assertEquals(201, post(Ada + "/incidents",
                "{'date': '2026-01-12', 'type': 'MedicalLeave', 'description': 'Flu'}").statusCode());

        assertEquals("Justified", readObject(get(day)).get("status").getAsString());
        assertEquals(0, readObject(get(day)).get("balanceMinutes").getAsInt());
        assertEquals(1, readArray(get(Ada + "/incidents?firstDay=2026-01-01&lastDay=2026-01-31")).size());
    }

    @Test
    void explains_why_a_report_is_not_possible() throws Exception {
        scheduleService.answer(404, "{}");
        assertEquals(404, get(Ada + "/report?date=2027-01-04").statusCode());
        assertEquals("[]", get(Ada + "/reports?firstDay=2027-01-04&lastDay=2027-01-10").body());

        scheduleService.stop();
        assertEquals(503, get(Ada + "/report?date=2027-01-04").statusCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "null", "{}", "[]", "{ not json", "{'type': 'Entry'}", "{'type': 'Lunch', 'origin': 'Web'}"})
    void rejects_incomplete_or_malformed_punches(String body) throws Exception {
        assertEquals(400, post(Ada + "/punches", body).statusCode());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/report", "/report?date=yesterday", "/reports?firstDay=2027-01-04",
            "/reports?firstDay=2027-01-04&lastDay=2027-01-01", "/punches?firstDay=2020-01-01&lastDay=2027-01-01"
    })
    void rejects_wrong_dates(String path) throws Exception {
        assertEquals(400, get(Ada + path).statusCode());
    }

    private String todayAsPeriod() {
        return "firstDay=" + today + "&lastDay=" + today;
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return send(HttpRequest.newBuilder(uriOf(path))
                .POST(HttpRequest.BodyPublishers.ofString(body.replace('\'', '"')))
                .build());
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

    private JsonObject readObject(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private JsonArray readArray(HttpResponse<String> response) {
        return JsonParser.parseString(response.body()).getAsJsonArray();
    }
}
