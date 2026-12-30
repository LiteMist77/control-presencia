package software.ulpgc.presence.infrastructure.adapters.deserializer;

import com.google.gson.Gson;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.Period;
import software.ulpgc.presence.architecture.model.time.TimeRange;
import software.ulpgc.presence.infrastructure.adapters.dto.SlotJson;
import software.ulpgc.presence.infrastructure.adapters.dto.WorkdayJson;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

public final class ExpectedWorkdayDeserializer {
    private final Gson gson = new Gson();
    private final ZoneId zone;

    public ExpectedWorkdayDeserializer(ZoneId zone) {
        this.zone = zone;
    }

    public ExpectedWorkday deserialize(String text) {
        WorkdayJson workday = gson.fromJson(text, WorkdayJson.class);
        LocalDate date = LocalDate.parse(workday.date());
        return new ExpectedWorkday(
                date,
                Period.ofOneDay(date).toTimeRange(zone),
                workday.slots().stream().map(slot -> toTimeRange(date, slot)).toList()
        );
    }

    private TimeRange toTimeRange(LocalDate date, SlotJson slot) {
        LocalTime start = LocalTime.parse(slot.start());
        LocalTime end = LocalTime.parse(slot.end());
        LocalDate lastDay = end.isAfter(start) ? date : date.plusDays(1);
        return new TimeRange(toInstant(date, start), toInstant(lastDay, end));
    }

    private Instant toInstant(LocalDate date, LocalTime time) {
        return date.atTime(time).atZone(zone).toInstant();
    }
}
