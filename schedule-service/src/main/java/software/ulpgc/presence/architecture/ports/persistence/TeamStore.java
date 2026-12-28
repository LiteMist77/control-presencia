package software.ulpgc.presence.architecture.ports.persistence;

import software.ulpgc.presence.architecture.model.assignment.Team;

import java.util.List;
import java.util.Optional;

public interface TeamStore {
    void save(Team team);

    Optional<Team> findByName(String name);

    List<Team> findAll();
}
