package software.ulpgc.presence.architecture.errors;

public final class ScheduleNotFound extends RuntimeException {

    public ScheduleNotFound(String name) {
        super("There is no schedule called " + name);
    }
}
