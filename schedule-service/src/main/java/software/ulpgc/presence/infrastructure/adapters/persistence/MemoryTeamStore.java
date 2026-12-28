package software.ulpgc.presence.infrastructure.adapters.persistence;

import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.ports.persistence.TeamStore;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;

public final class MemoryTeamStore implements TeamStore {
    private final Map<String, Team> teams = new ConcurrentSkipListMap<>();

    @Override
    public void save(Team team) {
        teams.put(team.name(), team);
    }

    @Override
    public Optional<Team> findByName(String name) {
        return Optional.ofNullable(teams.get(name));
    }

    @Override
    public List<Team> findAll() {
        return List.copyOf(teams.values());
    }
}
