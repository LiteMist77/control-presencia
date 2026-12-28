package software.ulpgc.presence;

import java.util.Map;

public record Settings(int port) {
    private static final String DefaultPort = "8091";

    public static Settings fromEnvironment(Map<String, String> environment) {
        return new Settings(Integer.parseInt(environment.getOrDefault("PORT", DefaultPort)));
    }
}
