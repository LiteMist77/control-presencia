package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.operations.support.PersonPeriod;
import software.ulpgc.presence.architecture.ports.persistence.IncidentStore;

import java.util.List;

public final class ListIncidentsOperation implements Operation<PersonPeriod, List<Incident>> {
    private final IncidentStore incidents;

    public ListIncidentsOperation(IncidentStore incidents) {
        this.incidents = incidents;
    }

    @Override
    public List<Incident> execute(PersonPeriod input) {
        return incidents.findByPersonDuring(input.personId(), input.period());
    }
}
