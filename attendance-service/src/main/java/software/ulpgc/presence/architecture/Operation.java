package software.ulpgc.presence.architecture;

public interface Operation<I, O> {
    O execute(I input);
}
