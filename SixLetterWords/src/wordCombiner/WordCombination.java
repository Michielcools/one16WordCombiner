package wordCombiner;

import java.util.List;
import java.util.Objects;

public record WordCombination(List<String> parts, String target) {

    public WordCombination {
        parts = List.copyOf(Objects.requireNonNull(parts, "parts must not be null"));
        target = Objects.requireNonNull(target, "target must not be null");
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("parts must not be empty");
        }
    }

    public String format() {
        return String.join("+", parts) + "=" + target;
    }
}