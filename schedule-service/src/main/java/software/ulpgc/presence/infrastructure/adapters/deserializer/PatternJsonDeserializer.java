package software.ulpgc.presence.infrastructure.adapters.deserializer;

import software.ulpgc.presence.architecture.domain.rules.ContinuousPattern;
import software.ulpgc.presence.architecture.domain.rules.OnCallPattern;
import software.ulpgc.presence.architecture.domain.rules.PatternWithExceptions;
import software.ulpgc.presence.architecture.domain.rules.RotatingShiftPattern;
import software.ulpgc.presence.architecture.domain.rules.SplitPattern;
import software.ulpgc.presence.architecture.model.schedule.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;
import software.ulpgc.presence.infrastructure.adapters.dto.PatternJson;
import software.ulpgc.presence.infrastructure.adapters.dto.PatternType;
import software.ulpgc.presence.infrastructure.adapters.dto.SlotJson;
import software.ulpgc.presence.infrastructure.adapters.dto.SpecialDayJson;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static software.ulpgc.presence.infrastructure.adapters.deserializer.RequiredField.require;
import static software.ulpgc.presence.infrastructure.adapters.deserializer.RequiredField.requireList;

public final class PatternJsonDeserializer {
    private final Map<PatternType, Function<PatternJson, WorkPattern>> readers = Map.of(
            PatternType.Continuous, this::readContinuous,
            PatternType.Split, this::readSplit,
            PatternType.RotatingShift, this::readRotatingShift,
            PatternType.OnCall, this::readOnCall
    );

    public WorkPattern deserialize(PatternJson json) {
        WorkPattern usualPattern = readers.get(require(json.type(), "type")).apply(json);
        return json.specialDays() == null
                ? usualPattern
                : new PatternWithExceptions(usualPattern, readSpecialDays(json.specialDays()));
    }

    private WorkPattern readContinuous(PatternJson json) {
        return new ContinuousPattern(readWorkingDays(json), readSlots(json.slots(), 1).getFirst());
    }

    private WorkPattern readSplit(PatternJson json) {
        List<TimeSlot> slots = readSlots(json.slots(), 2);
        return new SplitPattern(readWorkingDays(json), slots.getFirst(), slots.getLast());
    }

    private WorkPattern readRotatingShift(PatternJson json) {
        LocalDate firstDay = LocalDate.parse(require(json.firstDay(), "firstDay"));
        return new RotatingShiftPattern(firstDay, requireList(json.cycle(), "cycle").stream().map(this::readWorkday).toList());
    }

    private WorkPattern readOnCall(PatternJson json) {
        Set<LocalDate> dates = requireList(json.dates(), "dates").stream().map(LocalDate::parse).collect(Collectors.toSet());
        return new OnCallPattern(dates, readSlots(json.slots(), 1).getFirst());
    }

    private Set<DayOfWeek> readWorkingDays(PatternJson json) {
        return new HashSet<>(requireList(json.workingDays(), "workingDays"));
    }

    private Map<LocalDate, Workday> readSpecialDays(List<SpecialDayJson> specialDays) {
        Map<LocalDate, Workday> workdays = new HashMap<>();
        for (SpecialDayJson day : requireList(specialDays, "specialDays"))
            workdays.put(LocalDate.parse(require(day.date(), "date")), readWorkday(day.slots()));
        return workdays;
    }

    private Workday readWorkday(List<SlotJson> slots) {
        return new Workday(requireList(slots, "slots").stream().map(this::readSlot).toList());
    }

    private List<TimeSlot> readSlots(List<SlotJson> slots, int expectedCount) {
        if (requireList(slots, "slots").size() != expectedCount)
            throw new IllegalArgumentException("This type of schedule needs " + expectedCount + " slots");
        return slots.stream().map(this::readSlot).toList();
    }

    private TimeSlot readSlot(SlotJson slot) {
        return TimeSlot.between(require(slot.start(), "start"), require(slot.end(), "end"));
    }
}
