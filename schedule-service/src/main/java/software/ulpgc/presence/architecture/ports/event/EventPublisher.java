package software.ulpgc.presence.architecture.ports.event;

import software.ulpgc.presence.architecture.model.event.ScheduleEvent;

public interface EventPublisher {
    void publish(ScheduleEvent event);
}
