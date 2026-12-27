package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.event.ScheduleEvent;

public interface ScheduleEventListener {
    void onEvent(ScheduleEvent event);
}
