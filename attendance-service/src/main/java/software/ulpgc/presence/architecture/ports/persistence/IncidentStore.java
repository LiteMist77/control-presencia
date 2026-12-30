package software.ulpgc.presence.architecture.ports.persistence;

import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.model.time.Period;

import java.util.List;

public interface IncidentStore {
    void save(Incident incident);

    List<Incident> findByPersonDuring(String personId, Period period);
}
