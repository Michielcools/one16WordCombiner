package wordCombiner;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

public final class WordCombinationApp {

    private final WordProvider wordProvider;
    private final TwoWordCombinationFinder finder;

    public WordCombinationApp(WordProvider wordProvider, TwoWordCombinationFinder finder) {
        this.wordProvider = wordProvider;
        this.finder = finder;
    }

    public List<String> runFormatted() throws IOException {
        Collection<String> words = wordProvider.loadWords();
        System.out.println(words);
        return finder.findCombinations(words).stream()
                .map(WordCombination::format)
                .toList();
    }

    public static void main(String[] args) throws IOException {
        Path input = args.length > 0 ? Path.of(args[0]) : Path.of("input.txt");
        WordProvider provider = new FileWordProvider(input);
        TwoWordCombinationFinder finder = new TwoWordCombinationFinder(CombinationConfig.defaultConfig());
        WordCombinationApp app = new WordCombinationApp(provider, finder);

        app.runFormatted().forEach(System.out::println);
    }
}