package wordcombiner;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MultiWordCombinationFinderTest {

    @Test
    void maxLengthTwo_findsOnlyTwoWordCombinations() {
        CombinationConfig config = new CombinationConfig(6, 2);
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(config);

        List<String> words = List.of("foo", "bar", "foobar", "fo", "o", "f", "oobar");
        List<String> formatted = finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();

        assertTrue(formatted.contains("foo+bar=foobar"));
        assertTrue(formatted.contains("f+oobar=foobar"));
        assertFalse(formatted.contains("fo+o+bar=foobar"));
    }

    @Test
    void maxLengthThree_includesThreeWordCombinations() {
        CombinationConfig config = new CombinationConfig(6, 3);
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(config);

        List<String> words = List.of("foo", "bar", "foobar", "fo", "o");
        List<String> formatted = finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();

        assertTrue(formatted.contains("foo+bar=foobar"));
        assertTrue(formatted.contains("fo+o+bar=foobar"));
    }

    @Test
    void ignoresStandaloneTargetWordUnlessCombinedFromParts() {
        CombinationConfig config = new CombinationConfig(6, 3);
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(config);

        List<String> words = List.of("foobar");
        List<WordCombination> combinations = finder.findCombinations(words);

        assertTrue(combinations.isEmpty());
    }

    @Test
    void ignoresCombinedStringWhenNotPresentAsTargetWordInInput() {
        CombinationConfig config = new CombinationConfig(6, 3);
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(config);

        List<String> words = List.of("fo", "o", "bar");
        List<WordCombination> combinations = finder.findCombinations(words);

        assertTrue(combinations.isEmpty());
    }

    @Test
    void deduplicatesDuplicateInputWordsAndCombinations() {
        CombinationConfig config = new CombinationConfig(6, 2);
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(config);

        List<String> words = Arrays.asList("foo", "foo", "bar", "bar", "foobar", null, "  ");
        List<String> formatted = finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();

        assertEquals(List.of("foo+bar=foobar"), formatted);
    }

    @Test
    void nullInputCollection_throwsNullPointerException() {
        CombinationConfig config = new CombinationConfig(6, 2);
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(config);

        assertThrows(NullPointerException.class, () -> finder.findCombinations(null));
    }
    @Test
    void emptyWordList_returnsEmptyList() {
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(6, 3));

        assertTrue(finder.findCombinations(List.of()).isEmpty());
    }

    @Test
    void onlyBlankOrNullWords_returnsEmptyList() {
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(6, 3));

        assertTrue(finder.findCombinations(java.util.Arrays.asList(null, "", "   ", "\t\n")).isEmpty());
    }

    @Test
    void wordsLongerThanTargetLength_areIgnored() {
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(6, 3));

        List<String> words = List.of("foo", "bar", "foobar", "toolongword", "extraordinary");
        List<String> formatted = finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();

        assertEquals(List.of("foo+bar=foobar"), formatted);
    }

    @Test
    void nonTargetLengthWordsInInput_doNotFormFalseMatches() {
        // "abcdefg" has length 7, "abc" + "defg" = "abcdefg" (not a valid 6-letter target)
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(6, 2));

        List<String> words = List.of("abc", "defg", "abcdefg");

        assertTrue(finder.findCombinations(words).isEmpty());
    }

    @Test
    void reusingSameFragmentMultipleTimes_worksWhenAllowedByMaxLength() {
        // "aa" + "aa" + "aa" = "aaaaaa" (3 parts)
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(6, 3));

        List<String> words = List.of("aa", "aaaaaa");
        List<String> formatted = finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();

        assertEquals(List.of("aa+aa+aa=aaaaaa"), formatted);
    }

    @Test
    void reusingSameFragmentMultipleTimes_blockedWhenExceedingMaxLength() {
        // Requires 3 parts ("aa"+"aa"+"aa"), but maxCombinationLength is 2
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(6, 2));

        List<String> words = List.of("aa", "aaaaaa");

        assertTrue(finder.findCombinations(words).isEmpty());
    }

    @Test
    void orderMattersForConcatenation_findsDistinctPermutationsWhenBothTargetsExist() {
        // "ab" + "cd" = "abcd" and "cd" + "ab" = "cdab" (targetLength = 4)
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(4, 2));

        List<String> words = List.of("ab", "cd", "abcd", "cdab");
        List<String> formatted = finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();

        assertEquals(2, formatted.size());
        assertTrue(formatted.contains("ab+cd=abcd"));
        assertTrue(formatted.contains("cd+ab=cdab"));
    }

    @Test
    void trimsSurroundingWhitespaceAroundWords() {
        MultiWordCombinationFinder finder = new MultiWordCombinationFinder(new CombinationConfig(6, 2));

        List<String> words = List.of("  foo ", "\tbar\n", " foobar  ");
        List<String> formatted = finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();

        assertEquals(List.of("foo+bar=foobar"), formatted);
    }
}