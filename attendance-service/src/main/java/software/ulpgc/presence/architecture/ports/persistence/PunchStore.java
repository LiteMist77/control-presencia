package software.ulpgc.presence.architecture.ports.persistence;

import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.util.List;
import java.util.Optional;

public interface PunchStore {
    void save(Punch punch);

    Optional<Punch> findLastOf(String personId);

    List<Punch> findByPersonDuring(String personId, TimeRange period);
}
