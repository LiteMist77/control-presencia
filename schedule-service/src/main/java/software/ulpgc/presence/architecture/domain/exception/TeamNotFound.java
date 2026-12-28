package software.ulpgc.presence.architecture.domain.exception;

public final class TeamNotFound extends RuntimeException {

    public TeamNotFound(String name) {
        super("There is no team called " + name);
    }
}
