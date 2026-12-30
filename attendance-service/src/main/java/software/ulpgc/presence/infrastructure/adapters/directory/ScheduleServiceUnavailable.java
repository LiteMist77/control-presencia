package software.ulpgc.presence.infrastructure.adapters.directory;

public final class ScheduleServiceUnavailable extends RuntimeException {

    public ScheduleServiceUnavailable(Throwable cause) {
        super("The schedules are not available now, try again later", cause);
    }
}
