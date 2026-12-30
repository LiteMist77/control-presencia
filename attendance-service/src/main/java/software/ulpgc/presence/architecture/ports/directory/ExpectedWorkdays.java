package software.ulpgc.presence.architecture.ports.directory;

import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;

import java.time.LocalDate;
import java.util.Optional;

public interface ExpectedWorkdays {
    Optional<ExpectedWorkday> findWorkdayOf(String personId, LocalDate date);
}
