package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.Operation;
import software.ulpgc.presence.architecture.domain.exception.TeamAlreadyExists;
import software.ulpgc.presence.architecture.events.ScheduleEventPublisher;
import software.ulpgc.presence.architecture.model.assignment.Team;
import software.ulpgc.presence.architecture.model.event.TeamCreated;
import software.ulpgc.presence.architecture.ports.persistence.TeamStore;

import java.time.Clock;

public final class CreateTeamOperation implements Operation<Team, Team> {
    private final TeamStore teams;
    private final ScheduleEventPublisher publisher;
    private final Clock clock;

    public CreateTeamOperation(TeamStore teams, ScheduleEventPublisher publisher, Clock clock) {
        this.teams = teams;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Override
    public Team execute(Team team) {
        if (teams.findByName(team.name()).isPresent()) throw new TeamAlreadyExists(team.name());
        teams.save(team);
        publisher.publish(new TeamCreated(clock.instant(), team));
        return team;
    }
}
