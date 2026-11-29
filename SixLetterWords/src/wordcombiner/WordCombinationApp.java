package wordcombiner;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public final class WordCombinationApp {

    private static final String DEFAULT_INPUT_FILE = "input/input.txt";

    private final WordProvider wordProvider;
    private final CombinationFinder combinationFinder;

    public WordCombinationApp(WordProvider wordProvider, CombinationFinder combinationFinder) {
        this.wordProvider = Objects.requireNonNull(wordProvider, "wordProvider must not be null");
        this.combinationFinder = Objects.requireNonNull(combinationFinder, "combinationFinder must not be null");
    }

    public List<String> runFormatted() throws IOException {
        Collection<String> words = wordProvider.loadWords();
        return combinationFinder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();
    }

    public static void main(String[] args) throws IOException {
        CliOptions options = CliOptions.parse(args);

        WordProvider provider = new FileWordProvider(options.inputPath());
        CombinationFinder finder = createFinder(options.config());
        WordCombinationApp app = new WordCombinationApp(provider, finder);

        app.runFormatted().forEach(System.out::println);
    }

    private static CombinationFinder createFinder(CombinationConfig config) {
        if (config.maxCombinationLength() == 2) {
            return new TwoWordCombinationFinder(config);
        }
        return new MultiWordCombinationFinder(config);
    }

    record CliOptions(Path inputPath, CombinationConfig config) {
        static CliOptions parse(String[] args) {
            Path inputPath = Path.of(DEFAULT_INPUT_FILE);
            Integer maxLength = null;
            boolean fileSet = false;

            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                if ("--max-length".equals(arg)) {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("--max-length requires a numeric value");
                    }
                    maxLength = parsePositiveInt(args[++i], "--max-length");
                } else if (arg.startsWith("--max-length=")) {
                    maxLength = parsePositiveInt(arg.substring("--max-length=".length()), "--max-length");
                } else if (arg.startsWith("-")) {
                    throw new IllegalArgumentException("Unknown option: " + arg);
                } else if (!fileSet) {
                    inputPath = Path.of(arg);
                    fileSet = true;
                } else if (maxLength == null) {
                    maxLength = parsePositiveInt(arg, "maxCombinationLength");
                } else {
                    throw new IllegalArgumentException("Unexpected extra argument: " + arg);
                }
            }

            CombinationConfig config = (maxLength == null)
                    ? new CombinationConfig()
                    : new CombinationConfig(CombinationConfig.DEFAULT_TARGET_LENGTH, maxLength);

            return new CliOptions(inputPath, config);
        }

        private static int parsePositiveInt(String raw, String optionName) {
            try {
                return Integer.parseInt(raw.trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(optionName + " must be a valid integer, got: '" + raw + "'", ex);
            }
        }
    }
}