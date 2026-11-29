package wordcombiner;

import java.util.List;
import java.util.Objects;

public record WordCombination(List<String> parts, String target) {

    public WordCombination {
        parts = List.copyOf(Objects.requireNonNull(parts, "parts must not be null"));
        target = Objects.requireNonNull(target, "target must not be null");
        if (parts.size() < 2) {
            throw new IllegalArgumentException("Combination requires at least 2 words");
        }
    }

    public String format() {
        return String.join("+", parts) + "=" + target;
    }
}