package software.ulpgc.presence.architecture.model.assignment;

public record Person(String id) implements Assignee {

    public Person {
        if (id.isBlank()) throw new IllegalArgumentException("A person needs an identifier");
    }

    @Override
    public boolean includes(Person person) {
        return equals(person);
    }
}
