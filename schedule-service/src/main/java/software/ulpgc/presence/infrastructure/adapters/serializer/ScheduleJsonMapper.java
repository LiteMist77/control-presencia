package software.ulpgc.presence.infrastructure.adapters.serializer;

import software.ulpgc.presence.architecture.domain.rules.ContinuousPattern;
import software.ulpgc.presence.architecture.domain.rules.OnCallPattern;
import software.ulpgc.presence.architecture.domain.rules.PatternWithExceptions;
import software.ulpgc.presence.architecture.domain.rules.RotatingShiftPattern;
import software.ulpgc.presence.architecture.domain.rules.SplitPattern;
import software.ulpgc.presence.architecture.model.assignment.Person;
import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;
import software.ulpgc.presence.infrastructure.adapters.dto.PatternJson;
import software.ulpgc.presence.infrastructure.adapters.dto.PatternType;
import software.ulpgc.presence.infrastructure.adapters.dto.ScheduleJson;
import software.ulpgc.presence.infrastructure.adapters.dto.SlotJson;
import software.ulpgc.presence.infrastructure.adapters.dto.SpecialDayJson;
import software.ulpgc.presence.infrastructure.adapters.dto.TeamJson;
import software.ulpgc.presence.infrastructure.adapters.dto.WorkdayJson;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ScheduleJsonMapper {

    public ScheduleJson toScheduleJson(Schedule schedule) {
        return new ScheduleJson(schedule.name(), toPatternJson(schedule.pattern()));
    }

    public TeamJson toTeamJson(Team team) {
        return new TeamJson(team.name(), team.members().stream().map(Person::id).sorted().toList());
    }

    public WorkdayJson toWorkdayJson(LocalDate date, Workday workday) {
        return new WorkdayJson(
                date.toString(),
                workday.isDayOff(),
                toSlotsJson(workday.slots()),
                workday.expectedWorkingTime().toMinutes()
        );
    }

    private PatternJson toPatternJson(WorkPattern pattern) {
        return switch (pattern) {
            case ContinuousPattern continuous -> new PatternJson(
                    PatternType.Continuous, sortDays(continuous.workingDays()), null, toSlotsJson(List.of(continuous.slot())), null, null, null);
            case SplitPattern split -> new PatternJson(
                    PatternType.Split, sortDays(split.workingDays()), null, toSlotsJson(List.of(split.firstSlot(), split.secondSlot())), null, null, null);
            case RotatingShiftPattern rotating -> new PatternJson(
                    PatternType.RotatingShift, null, null, null, rotating.firstDay().toString(), toCycleJson(rotating.cycle()), null);
            case OnCallPattern onCall -> new PatternJson(
                    PatternType.OnCall, null, toDatesJson(onCall.dates()), toSlotsJson(List.of(onCall.slot())), null, null, null);
            case PatternWithExceptions special -> toPatternJson(special.usualPattern())
                    .withSpecialDays(toSpecialDaysJson(special.exceptions()));
            default -> throw new IllegalStateException("Unknown type of schedule: " + pattern);
        };
    }

    private List<DayOfWeek> sortDays(Set<DayOfWeek> days) {
        return days.stream().sorted().toList();
    }

    private List<String> toDatesJson(Set<LocalDate> dates) {
        return dates.stream().sorted().map(LocalDate::toString).toList();
    }

    private List<List<SlotJson>> toCycleJson(List<Workday> cycle) {
        return cycle.stream().map(workday -> toSlotsJson(workday.slots())).toList();
    }

    private List<SpecialDayJson> toSpecialDaysJson(Map<LocalDate, Workday> specialDays) {
        return specialDays.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(day -> new SpecialDayJson(day.getKey().toString(), toSlotsJson(day.getValue().slots())))
                .toList();
    }

    private List<SlotJson> toSlotsJson(List<TimeSlot> slots) {
        return slots.stream().map(slot -> new SlotJson(slot.start().toString(), slot.end().toString())).toList();
    }
}
