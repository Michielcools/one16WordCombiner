package wordcombiner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class TwoWordCombinationFinder implements CombinationFinder {

    private final CombinationConfig config;

    public TwoWordCombinationFinder(CombinationConfig config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
    }

    public List<WordCombination> findCombinations(Collection<String> rawWords) {
        Objects.requireNonNull(rawWords, "rawWords must not be null");

        Set<String> dictionary = new HashSet<>();
        List<String> targets = new ArrayList<>();

        for (String raw : rawWords) {
            if (raw == null) {
                continue;
            }
            String normalized = raw.trim();
            if (normalized.isEmpty()) {
                continue;
            }
            if (dictionary.add(normalized) && normalized.length() == config.targetLength()) {
                targets.add(normalized);
            }
        }

        List<WordCombination> results = new ArrayList<>();
        int targetLength = config.targetLength();

        for (String target : targets) {
            for (int splitIndex = 1; splitIndex < targetLength; splitIndex++) {
                String prefix = target.substring(0, splitIndex);
                String suffix = target.substring(splitIndex);

                if (dictionary.contains(prefix) && dictionary.contains(suffix)) {
                    results.add(new WordCombination(List.of(prefix, suffix), target));
                }
            }
        }

        return results;
    }
}