package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.PunchGuard;
import software.ulpgc.presence.architecture.domain.exception.AttendanceRuleViolation;
import software.ulpgc.presence.architecture.model.event.PunchRecorded;
import software.ulpgc.presence.architecture.model.event.PunchRejected;
import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.punch.PunchOrigin;
import software.ulpgc.presence.architecture.model.punch.PunchType;
import software.ulpgc.presence.architecture.ports.event.EventPublisher;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;

import java.time.Clock;

public final class RecordPunchOperation implements Operation<RecordPunchOperation.Input, Punch> {
    private final PunchStore punches;
    private final PunchGuard guard;
    private final EventPublisher publisher;
    private final Clock clock;

    public RecordPunchOperation(PunchStore punches, PunchGuard guard, EventPublisher publisher, Clock clock) {
        this.punches = punches;
        this.guard = guard;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Punch execute(Input input) {
        Punch punch = new Punch(input.personId(), input.type(), clock.instant(), input.origin());
        checkIsCoherentOrAnnounceRejection(punch);
        punches.save(punch);
        publisher.publish(new PunchRecorded(punch.at(), punch));
        return punch;
    }

    private void checkIsCoherentOrAnnounceRejection(Punch punch) {
        try {
            guard.checkIsCoherent(punch, punches.findLastOf(punch.personId()));
        } catch (AttendanceRuleViolation violation) {
            publisher.publish(new PunchRejected(punch.at(), punch, violation.getMessage()));
            throw violation;
        }
    }

    public record Input(String personId, PunchType type, PunchOrigin origin) {
    }
}
