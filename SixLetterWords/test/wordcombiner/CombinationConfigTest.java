package wordcombiner;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CombinationConfigTest {

    @Test
    void defaultConfig_usesTargetSixAndMaxTwo() {
        CombinationConfig config = new CombinationConfig();

        assertEquals(6, config.targetLength());
        assertEquals(2, config.maxCombinationLength());
    }

    @Test
    void customValidConfig_retainsValues() {
        CombinationConfig config = new CombinationConfig(6, 3);

        assertEquals(6, config.targetLength());
        assertEquals(3, config.maxCombinationLength());
    }

    @Test
    void targetLengthLessThanTwo_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new CombinationConfig(1, 2));
    }

    @Test
    void maxCombinationLengthLessThanTwo_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new CombinationConfig(6, 1));
    }

    @Test
    void maxCombinationLengthGreaterThanTargetLength_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new CombinationConfig(6, 7));
    }
}