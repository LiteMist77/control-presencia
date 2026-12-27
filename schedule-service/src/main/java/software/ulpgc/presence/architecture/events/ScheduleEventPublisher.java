package software.ulpgc.presence.architecture.events;

import software.ulpgc.presence.architecture.model.event.ScheduleEvent;
import software.ulpgc.presence.architecture.ports.event.ScheduleEventListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ScheduleEventPublisher {
    private final List<ScheduleEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(ScheduleEventListener listener) {
        listeners.add(listener);
    }

    public void publish(ScheduleEvent event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }
}
