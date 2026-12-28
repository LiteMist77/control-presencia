package software.ulpgc.presence.infrastructure.adapters.deserializer;

import java.util.List;

public final class RequiredField {

    private RequiredField() {
    }

    public static <T> T require(T value, String name) {
        if (value == null) throw new IllegalArgumentException("Missing or unknown field: " + name);
        return value;
    }

    public static <T> List<T> requireList(List<T> values, String name) {
        for (T value : require(values, name))
            require(value, name);
        return values;
    }
}
