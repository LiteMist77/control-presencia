package software.ulpgc.presence.infrastructure.adapters.dto;

import software.ulpgc.presence.architecture.model.punch.PunchOrigin;
import software.ulpgc.presence.architecture.model.punch.PunchType;

public record RecordPunchJson(PunchType type, PunchOrigin origin) {
}
