package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.domain.exception.AlreadyInside;
import software.ulpgc.presence.architecture.domain.exception.NotInside;
import software.ulpgc.presence.architecture.model.punch.Punch;

import java.util.Optional;

public final class PunchGuard {

    public void checkIsCoherent(Punch punch, Optional<Punch> previous) {
        boolean isInside = previous.map(Punch::isEntry).orElse(false);
        if (punch.isEntry() && isInside) throw new AlreadyInside(punch.personId());
        if (!punch.isEntry() && !isInside) throw new NotInside(punch.personId());
    }
}
