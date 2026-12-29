package tests;

import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.punch.PunchOrigin;
import software.ulpgc.presence.architecture.model.punch.PunchType;
import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;
import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class Times {
    public static final LocalDate Monday = LocalDate.parse("2027-01-04");

    private Times() {
    }

    public static Instant at(String time) {
        return Instant.parse("2027-01-04T" + time + ":00Z");
    }

    public static Instant nextDayAt(String time) {
        return Instant.parse("2027-01-05T" + time + ":00Z");
    }

    public static TimeRange range(String start, String end) {
        return new TimeRange(at(start), at(end));
    }

    public static ExpectedWorkday workdayWith(TimeRange... slots) {
        return new ExpectedWorkday(Monday, new TimeRange(at("00:00"), nextDayAt("00:00")), List.of(slots));
    }

    public static Punch entry(Instant at) {
        return new Punch("ada", PunchType.Entry, at, PunchOrigin.Web);
    }

    public static Punch exit(Instant at) {
        return new Punch("ada", PunchType.Exit, at, PunchOrigin.Web);
    }
}
