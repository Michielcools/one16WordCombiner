package wordcombiner;

import java.util.Collection;
import java.util.List;

@FunctionalInterface
public interface CombinationFinder {
    List<WordCombination> findCombinations(Collection<String> rawWords);
}