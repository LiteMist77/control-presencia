package software.ulpgc.presence.infrastructure.adapters.dto;

import software.ulpgc.presence.architecture.model.punch.PunchOrigin;
import software.ulpgc.presence.architecture.model.punch.PunchType;

public record PunchJson(String personId, PunchType type, String at, PunchOrigin origin) {
}
