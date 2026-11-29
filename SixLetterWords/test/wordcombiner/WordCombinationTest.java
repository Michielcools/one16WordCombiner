package wordcombiner;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordCombinationTest {

    @Test
    void format_joinsPartsWithPlusAndEqualsTarget() {
        WordCombination combination = new WordCombination(List.of("fo", "o", "bar"), "foobar");

        assertEquals("fo+o+bar=foobar", combination.format());
    }

    @Test
    void fewerThanTwoParts_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new WordCombination(List.of("foobar"), "foobar"));
    }
}