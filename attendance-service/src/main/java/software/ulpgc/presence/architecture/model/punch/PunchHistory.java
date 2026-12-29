package software.ulpgc.presence.architecture.model.punch;

import software.ulpgc.presence.architecture.model.time.TimeRange;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

public record PunchHistory(List<Punch> punches) {

    public PunchHistory {
        punches = punches.stream().sorted(Comparator.comparing(Punch::at)).toList();
    }

    public boolean isEmpty() {
        return punches.isEmpty();
    }

    public boolean endsInside() {
        return !isEmpty() && punches.getLast().isEntry();
    }

    public PunchHistory enteredDuring(TimeRange period) {
        return new PunchHistory(IntStream.range(0, punches.size())
                .filter(index -> hasEntryDuring(period, index))
                .mapToObj(punches::get)
                .toList());
    }

    public List<TimeRange> staysClosedAt(Instant closing) {
        return IntStream.range(0, punches.size())
                .filter(index -> punches.get(index).isEntry())
                .mapToObj(index -> new TimeRange(punches.get(index).at(), exitAfter(index, closing)))
                .toList();
    }

    private boolean hasEntryDuring(TimeRange period, int index) {
        int entryIndex = punches.get(index).isEntry() ? index : index - 1;
        return entryIndex >= 0 && period.contains(punches.get(entryIndex).at());
    }

    private Instant exitAfter(int entryIndex, Instant closing) {
        return entryIndex + 1 < punches.size() ? punches.get(entryIndex + 1).at() : closing;
    }
}
