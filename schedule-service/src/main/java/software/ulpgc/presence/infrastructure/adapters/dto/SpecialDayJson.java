package software.ulpgc.presence.infrastructure.adapters.dto;

import java.util.List;

public record SpecialDayJson(String date, List<SlotJson> slots) {
}
