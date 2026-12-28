package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.ports.persistence.TeamStore;

import java.util.List;

public final class ListTeamsOperation implements Operation<Void, List<Team>> {
    private final TeamStore teams;

    public ListTeamsOperation(TeamStore teams) {
        this.teams = teams;
    }

    @Override
    public List<Team> execute(Void input) {
        return teams.findAll();
    }
}
