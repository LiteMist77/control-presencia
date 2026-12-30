package software.ulpgc.presence.architecture.model.report;

public enum DayStatus {
    DayOff, NotStarted, Absent, Justified, Working, Away, Finished, MissingExit;

    public boolean isWithoutPunches() {
        return this == NotStarted || this == Absent;
    }
}
