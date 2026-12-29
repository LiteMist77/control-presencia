package software.ulpgc.presence.architecture.model.event;

import java.time.Instant;

public sealed interface AttendanceEvent permits PunchRecorded, PunchRejected {
    Instant occurredAt();
}
