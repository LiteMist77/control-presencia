package software.ulpgc.presence.infrastructure.adapters.dto;

import java.time.DayOfWeek;
import java.util.List;

public record PatternJson(
        PatternType type,
        List<DayOfWeek> workingDays,
        List<String> dates,
        List<SlotJson> slots,
        String firstDay,
        List<List<SlotJson>> cycle,
        List<SpecialDayJson> specialDays
) {

    public PatternJson withSpecialDays(List<SpecialDayJson> specialDays) {
        return new PatternJson(type, workingDays, dates, slots, firstDay, cycle, specialDays);
    }
}
