package software.ulpgc.presence;

import java.time.ZoneId;
import java.util.Map;

public record Settings(int port, String scheduleServiceAddress, ZoneId zone) {
    private static final String DefaultPort = "8092";
    private static final String DefaultScheduleServiceAddress = "http://localhost:8091";
    private static final String DefaultZone = "Atlantic/Canary";

    public static Settings fromEnvironment(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", DefaultPort)),
                environment.getOrDefault("SCHEDULE_SERVICE_ADDRESS", DefaultScheduleServiceAddress),
                ZoneId.of(environment.getOrDefault("TIME_ZONE", DefaultZone))
        );
    }
}
