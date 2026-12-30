package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.model.time.Period;
import software.ulpgc.presence.architecture.ports.persistence.IncidentStore;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MemoryIncidentStore implements IncidentStore {
    private final List<Incident> incidents = new CopyOnWriteArrayList<>();

    @Override
    public void save(Incident incident) {
        incidents.add(incident);
    }

    @Override
    public List<Incident> findByPersonDuring(String personId, Period period) {
        return incidents.stream()
                .filter(incident -> incident.personId().equals(personId))
                .filter(incident -> period.includes(incident.date()))
                .toList();
    }
}
