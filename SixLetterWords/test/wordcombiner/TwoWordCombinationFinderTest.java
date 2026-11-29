package wordcombiner;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TwoWordCombinationFinderTest {

    private final TwoWordCombinationFinder finder =
            new TwoWordCombinationFinder(new CombinationConfig());

    @Test
    void findsTwoWordCombinationForExampleInput() {
        List<String> formatted = finder.findCombinations(List.of("foobar", "fo", "obar"))
                .stream()
                .map(WordCombination::format)
                .toList();

        assertEquals(List.of("fo+obar=foobar"), formatted);
    }

    @Test
    void deduplicatesRepeatedWordsInInput() {
        List<WordCombination> results = finder.findCombinations(
                List.of("foobar", "foobar", "fo", "fo", "obar", "obar")
        );

        assertEquals(1, results.size());
        assertEquals("fo+obar=foobar", results.get(0).format());
    }

    @Test
    void supportsMultipleValidSplitsForSameTarget() {
        List<String> formatted = finder.findCombinations(
                List.of("abcdef", "ab", "cdef", "abcd", "ef")
        ).stream().map(WordCombination::format).toList();

        assertEquals(List.of("ab+cdef=abcdef", "abcd+ef=abcdef"), formatted);
    }

    @Test
    void ignoresWordsThatDoNotFormTargetCombination() {
        List<WordCombination> results = finder.findCombinations(
                List.of("foobar", "fo", "xyz", "toolongword", "a", "  ")
        );

        assertTrue(results.isEmpty());
    }


    @Test
    void rejectsInvalidTargetLength() {
        assertThrows(IllegalArgumentException.class, () -> new CombinationConfig(1));
    }

    @Test
    void loadsWordsFromFile(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("input.txt");
        Files.writeString(file, "foobar\nfo\nobar\n");

        WordCombinationApp app = new WordCombinationApp(new FileWordProvider(file), finder);
        assertEquals(List.of("fo+obar=foobar"), app.runFormatted());
    }
}