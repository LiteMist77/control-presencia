package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.operations.support.PersonPeriod;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;

import java.time.ZoneId;
import java.util.List;

public final class ListPunchesOperation implements Operation<PersonPeriod, List<Punch>> {
    private final PunchStore punches;
    private final ZoneId zone;

    public ListPunchesOperation(PunchStore punches, ZoneId zone) {
        this.punches = punches;
        this.zone = zone;
    }

    @Override
    public List<Punch> execute(PersonPeriod input) {
        return punches.findByPersonDuring(input.personId(), input.period().toTimeRange(zone));
    }
}
