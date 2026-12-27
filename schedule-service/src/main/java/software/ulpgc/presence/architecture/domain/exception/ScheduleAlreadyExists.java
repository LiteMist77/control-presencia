package software.ulpgc.presence.architecture.domain.exception;

public final class ScheduleAlreadyExists extends RuntimeException {

    public ScheduleAlreadyExists(String name) {
        super("There is already a schedule called " + name);
    }
}
