package wordCombiner;

import java.io.IOException;
import java.util.Collection;

@FunctionalInterface
public interface WordProvider {
    Collection<String> loadWords() throws IOException;
}