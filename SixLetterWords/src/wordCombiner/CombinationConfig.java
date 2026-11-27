package wordCombiner;

public record CombinationConfig(int targetLength) {

    public static final int DEFAULT_TARGET_LENGTH = 6;

    public CombinationConfig {
        if (targetLength < 2) {
            throw new IllegalArgumentException("targetLength must be at least 2 for two-word combinations");
        }
    }

    public static CombinationConfig defaultConfig() {
        return new CombinationConfig(DEFAULT_TARGET_LENGTH);
    }
}