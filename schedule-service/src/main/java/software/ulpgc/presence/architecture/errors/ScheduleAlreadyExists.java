package software.ulpgc.presence.architecture.errors;

public final class ScheduleAlreadyExists extends RuntimeException {

    public ScheduleAlreadyExists(String name) {
        super("There is already a schedule called " + name);
    }
}
