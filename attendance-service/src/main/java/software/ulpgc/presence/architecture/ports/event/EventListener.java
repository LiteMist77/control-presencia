package software.ulpgc.presence.architecture.ports.event;

import software.ulpgc.presence.architecture.model.event.AttendanceEvent;

public interface EventListener {
    void onEvent(AttendanceEvent event);
}
