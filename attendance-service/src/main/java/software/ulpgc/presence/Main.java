package software.ulpgc.presence;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Settings settings = Settings.fromEnvironment(System.getenv());
        Assembly.createServer(settings).start(settings.port());
    }
}
