package software.ulpgc.presence.infrastructure.adapters.event;

import software.ulpgc.presence.architecture.model.event.AttendanceEvent;
import software.ulpgc.presence.architecture.ports.event.EventListener;
import software.ulpgc.presence.architecture.ports.event.EventPublisher;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class AttendanceEventPublisher implements EventPublisher {
    private final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(EventListener listener) {
        listeners.add(listener);
    }

    @Override
    public void publish(AttendanceEvent event) {
        listeners.forEach(listener -> listener.onEvent(event));
    }
}
