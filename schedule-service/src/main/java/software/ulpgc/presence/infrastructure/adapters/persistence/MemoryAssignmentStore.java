package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.ScheduleAssignments;
import software.ulpgc.presence.architecture.ports.persistence.AssignmentStore;

import java.util.concurrent.atomic.AtomicReference;

public final class MemoryAssignmentStore implements AssignmentStore {
    private final AtomicReference<ScheduleAssignments> assignments = new AtomicReference<>(ScheduleAssignments.empty());

    @Override
    public void save(Assignment assignment) {
        assignments.updateAndGet(current -> current.assign(assignment));
    }

    @Override
    public ScheduleAssignments loadAll() {
        return assignments.get();
    }
}
