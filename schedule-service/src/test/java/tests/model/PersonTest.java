package tests.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.ulpgc.presence.architecture.model.assignment.Person;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void needs_an_identifier(String id) {
        assertThrows(IllegalArgumentException.class, () -> new Person(id));
    }
}
