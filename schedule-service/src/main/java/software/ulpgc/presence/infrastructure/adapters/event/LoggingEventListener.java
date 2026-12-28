package software.ulpgc.presence.infrastructure.adapters.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.ulpgc.presence.architecture.model.event.ScheduleEvent;
import software.ulpgc.presence.architecture.ports.event.ScheduleEventListener;

public final class LoggingEventListener implements ScheduleEventListener {
    private static final Logger Log = LoggerFactory.getLogger(LoggingEventListener.class);

    @Override
    public void onEvent(ScheduleEvent event) {
        Log.info("{}", event);
    }
}
