package tests.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.PunchGuard;
import software.ulpgc.presence.architecture.domain.exception.AlreadyInside;
import software.ulpgc.presence.architecture.domain.exception.NotInside;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static tests.Times.*;

class PunchGuardTest {
    private final PunchGuard guard = new PunchGuard();

    @Test
    void entries_and_exits_alternate() {
        assertDoesNotThrow(() -> guard.checkIsCoherent(entry(at("08:00")), Optional.empty()));
        assertDoesNotThrow(() -> guard.checkIsCoherent(exit(at("15:00")), Optional.of(entry(at("08:00")))));
        assertDoesNotThrow(() -> guard.checkIsCoherent(entry(at("16:00")), Optional.of(exit(at("15:00")))));
    }

    @Test
    void nobody_enters_twice_in_a_row() {
        assertThrows(AlreadyInside.class, () -> guard.checkIsCoherent(entry(at("08:01")), Optional.of(entry(at("08:00")))));
    }

    @Test
    void nobody_leaves_without_having_entered() {
        assertThrows(NotInside.class, () -> guard.checkIsCoherent(exit(at("08:00")), Optional.empty()));
        assertThrows(NotInside.class, () -> guard.checkIsCoherent(exit(at("15:01")), Optional.of(exit(at("15:00")))));
    }
}
