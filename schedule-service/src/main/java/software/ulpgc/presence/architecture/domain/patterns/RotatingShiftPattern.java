package software.ulpgc.presence.architecture.domain.patterns;

import software.ulpgc.presence.architecture.model.schedule.WorkPattern;
import software.ulpgc.presence.architecture.model.schedule.Workday;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public record RotatingShiftPattern(LocalDate firstDay, List<Workday> cycle) implements WorkPattern {

    public RotatingShiftPattern {
        cycle = List.copyOf(cycle);
        if (cycle.isEmpty()) throw new IllegalArgumentException("A shift rotation needs at least one day");
    }

    @Override
    public Workday workdayOn(LocalDate date) {
        return cycle.get(positionInCycle(date));
    }

    private int positionInCycle(LocalDate date) {
        return Math.floorMod(ChronoUnit.DAYS.between(firstDay, date), cycle.size());
    }
}
