package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.ScheduleAssignments;

public interface AssignmentStore {
    void save(Assignment assignment);

    ScheduleAssignments loadAll();
}
