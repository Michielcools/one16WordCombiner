package wordcombiner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class MultiWordCombinationFinder implements CombinationFinder {

    private static final int MIN_PARTS = 2;

    private final CombinationConfig config;

    public MultiWordCombinationFinder(CombinationConfig config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
    }

    @Override
    public List<WordCombination> findCombinations(Collection<String> words) {
        Objects.requireNonNull(words, "words must not be null");

        int targetLength = config.targetLength();
        int maxParts = config.maxCombinationLength();

        Set<String> validTargets = new HashSet<>();
        Set<String> uniqueFragments = new LinkedHashSet<>();

        for (String rawWord : words) {
            if (rawWord == null) {
                continue;
            }
            String word = rawWord.trim();
            if (word.isEmpty() || word.length() > targetLength) {
                continue;
            }
            if (word.length() == targetLength) {
                validTargets.add(word);
            } else {
                uniqueFragments.add(word);
            }
        }

        if (validTargets.isEmpty() || uniqueFragments.isEmpty()) {
            return List.of();
        }

        List<String> fragments = uniqueFragments.stream()
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();

        int maxFragmentLength = fragments.stream()
                .mapToInt(String::length)
                .max()
                .orElse(0);

        Set<String> validPrefixes = buildPrefixes(validTargets, targetLength);
        Set<WordCombination> results = new LinkedHashSet<>();
        List<String> currentParts = new ArrayList<>(maxParts);

        backtrack(
                fragments,
                maxFragmentLength,
                targetLength,
                maxParts,
                validTargets,
                validPrefixes,
                "",
                currentParts,
                results
        );

        return List.copyOf(results);
    }

    private void backtrack(
            List<String> fragments,
            int maxFragmentLength,
            int targetLength,
            int maxParts,
            Set<String> validTargets,
            Set<String> validPrefixes,
            String currentWord,
            List<String> currentParts,
            Set<WordCombination> results
    ) {
        int currentLength = currentWord.length();
        int partsCount = currentParts.size();

        if (partsCount >= maxParts || currentLength >= targetLength) {
            return;
        }

        int remainingSlots = maxParts - partsCount;
        if (currentLength + remainingSlots * maxFragmentLength < targetLength) {
            return;
        }

        for (String fragment : fragments) {
            int nextLength = currentLength + fragment.length();
            if (nextLength > targetLength) {
                continue;
            }

            String nextWord = currentWord + fragment;
            if (nextLength == targetLength) {
                if (partsCount + 1 >= MIN_PARTS && validTargets.contains(nextWord)) {
                    currentParts.add(fragment);
                    results.add(new WordCombination(currentParts, nextWord));
                    currentParts.remove(currentParts.size() - 1);
                }
                continue;
            }

            if (!validPrefixes.contains(nextWord)) {
                continue;
            }

            currentParts.add(fragment);
            backtrack(
                    fragments,
                    maxFragmentLength,
                    targetLength,
                    maxParts,
                    validTargets,
                    validPrefixes,
                    nextWord,
                    currentParts,
                    results
            );
            currentParts.remove(currentParts.size() - 1);
        }
    }

    private static Set<String> buildPrefixes(Set<String> targets, int targetLength) {
        Set<String> prefixes = new HashSet<>();
        for (String target : targets) {
            for (int len = 1; len < targetLength; len++) {
                prefixes.add(target.substring(0, len));
            }
        }
        return prefixes;
    }
}