package software.ulpgc.presence.architecture.ports.directory;

import software.ulpgc.presence.architecture.model.report.ExpectedWorkday;

import java.time.LocalDate;

public interface ExpectedWorkdays {
    ExpectedWorkday findWorkdayOf(String personId, LocalDate date);
}
