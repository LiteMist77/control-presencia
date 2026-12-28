package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.exception.TeamNotFound;
import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.ports.persistence.TeamStore;

public final class FindTeamOperation implements Operation<String, Team> {
    private final TeamStore teams;

    public FindTeamOperation(TeamStore teams) {
        this.teams = teams;
    }

    @Override
    public Team execute(String name) {
        return teams.findByName(name).orElseThrow(() -> new TeamNotFound(name));
    }
}
