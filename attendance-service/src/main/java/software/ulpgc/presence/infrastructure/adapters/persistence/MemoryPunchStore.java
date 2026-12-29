package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.punch.Punch;
import software.ulpgc.presence.architecture.model.time.TimeRange;
import software.ulpgc.presence.architecture.ports.persistence.PunchStore;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

public final class MemoryPunchStore implements PunchStore {
    private final List<Punch> punches = new CopyOnWriteArrayList<>();

    @Override
    public void save(Punch punch) {
        punches.add(punch);
    }

    @Override
    public Optional<Punch> findLastOf(String personId) {
        return punchesOf(personId).max(Comparator.comparing(Punch::at));
    }

    @Override
    public List<Punch> findByPersonDuring(String personId, TimeRange period) {
        return punchesOf(personId).filter(punch -> period.contains(punch.at())).toList();
    }

    private Stream<Punch> punchesOf(String personId) {
        return punches.stream().filter(punch -> punch.personId().equals(personId));
    }
}
