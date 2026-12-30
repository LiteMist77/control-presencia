package software.ulpgc.presence.architecture.model.incident;

public enum IncidentType {
    MedicalLeave(true),
    Vacation(true),
    PersonalLeave(true),
    ForgottenPunch(false),
    Other(false);

    private final boolean justifiesAbsence;

    IncidentType(boolean justifiesAbsence) {
        this.justifiesAbsence = justifiesAbsence;
    }

    public boolean justifiesAbsence() {
        return justifiesAbsence;
    }
}
