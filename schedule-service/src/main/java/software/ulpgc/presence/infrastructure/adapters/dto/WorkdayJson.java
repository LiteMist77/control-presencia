package software.ulpgc.presence.infrastructure.adapters.dto;

import java.util.List;

public record WorkdayJson(String date, boolean dayOff, List<SlotJson> slots, long expectedMinutes) {
}
