package wordcombiner;

public record CombinationConfig(int targetLength, int maxCombinationLength) {

    public static final int DEFAULT_TARGET_LENGTH = 6;
    public static final int DEFAULT_MAX_COMBINATION_LENGTH = 2;

    public CombinationConfig() {
        this(DEFAULT_TARGET_LENGTH, DEFAULT_MAX_COMBINATION_LENGTH);
    }

    public CombinationConfig(int targetLength) {
        this(targetLength, DEFAULT_MAX_COMBINATION_LENGTH);
    }

    public CombinationConfig {
        if (targetLength < 2) {
            throw new IllegalArgumentException(
                    "targetLength must be at least 2, got: " + targetLength
            );
        }
        if (maxCombinationLength < 2) {
            throw new IllegalArgumentException(
                    "maxCombinationLength must be at least 2, got: " + maxCombinationLength
            );
        }
        if (maxCombinationLength > targetLength) {
            throw new IllegalArgumentException(
                    "maxCombinationLength (" + maxCombinationLength + ") cannot exceed targetLength (" + targetLength + ")"
            );
        }
    }
}