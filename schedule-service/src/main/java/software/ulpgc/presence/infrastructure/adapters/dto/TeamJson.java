package software.ulpgc.presence.infrastructure.adapters.dto;

import java.util.List;

public record TeamJson(String name, List<String> members) {
}
