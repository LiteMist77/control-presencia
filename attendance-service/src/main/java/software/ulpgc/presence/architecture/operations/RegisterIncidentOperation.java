package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.model.event.IncidentRegistered;
import software.ulpgc.presence.architecture.model.incident.Incident;
import software.ulpgc.presence.architecture.model.incident.IncidentType;
import software.ulpgc.presence.architecture.ports.event.EventPublisher;
import software.ulpgc.presence.architecture.ports.persistence.IncidentStore;

import java.time.Clock;
import java.time.LocalDate;

public final class RegisterIncidentOperation implements Operation<RegisterIncidentOperation.Input, Incident> {
    private final IncidentStore incidents;
    private final EventPublisher publisher;
    private final Clock clock;

    public RegisterIncidentOperation(IncidentStore incidents, EventPublisher publisher, Clock clock) {
        this.incidents = incidents;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Incident execute(Input input) {
        Incident incident = new Incident(
                input.personId(), input.date(), input.type(), input.description(), clock.instant()
        );
        incidents.save(incident);
        publisher.publish(new IncidentRegistered(incident.registeredAt(), incident));
        return incident;
    }

    public record Input(String personId, LocalDate date, IncidentType type, String description) {
    }
}
