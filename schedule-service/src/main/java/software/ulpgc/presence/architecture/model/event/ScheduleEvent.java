package software.ulpgc.presence.architecture.model.event;

import java.time.Instant;

public sealed interface ScheduleEvent permits ScheduleDefined, TeamCreated, ScheduleAssigned {
    Instant occurredAt();
}
