package software.ulpgc.presence.infrastructure.adapters.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.presence.architecture.model.event.AttendanceEvent;
import software.ulpgc.presence.architecture.ports.event.EventListener;

public final class LoggingEventListener implements EventListener {
    private static final Logger Log = LoggerFactory.getLogger(LoggingEventListener.class);

    @Override
    public void onEvent(AttendanceEvent event) {
        Log.info("{}", event);
    }
}
