package software.ulpgc.presence.architecture.model.assignment;

public record Person(String id, String name) implements Assignee {

    @Override
    public boolean includes(Person person) {
        return equals(person);
    }
}
