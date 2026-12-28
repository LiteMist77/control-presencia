package software.ulpgc.presence.architecture.model.assignment;

import java.util.Set;

public record Team(String name, Set<Person> members) implements Assignee {

    public Team {
        if (name.isBlank()) throw new IllegalArgumentException("A team needs a name");
        members = Set.copyOf(members);
    }

    @Override
    public boolean includes(Person person) {
        return members.contains(person);
    }
}
