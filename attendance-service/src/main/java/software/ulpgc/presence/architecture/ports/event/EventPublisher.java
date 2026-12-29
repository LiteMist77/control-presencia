package software.ulpgc.presence.architecture.ports.event;

import software.ulpgc.presence.architecture.model.event.AttendanceEvent;

public interface EventPublisher {
    void publish(AttendanceEvent event);
}
