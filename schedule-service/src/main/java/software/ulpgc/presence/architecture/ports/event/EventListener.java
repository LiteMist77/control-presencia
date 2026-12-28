package software.ulpgc.presence.architecture.ports.event;

import software.ulpgc.presence.architecture.model.event.ScheduleEvent;

public interface EventListener {
    void onEvent(ScheduleEvent event);
}
