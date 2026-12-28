package software.ulpgc.presence.infrastructure.adapters.event;

import software.ulpgc.presence.architecture.model.event.ScheduleEvent;
import software.ulpgc.presence.architecture.ports.event.EventListener;
import software.ulpgc.presence.architecture.ports.event.EventPublisher;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ScheduleEventPublisher implements EventPublisher {
    private final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(EventListener listener) {
        listeners.add(listener);
    }

    @Override
    public void publish(ScheduleEvent event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }
}
