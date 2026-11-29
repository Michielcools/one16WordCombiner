package wordcombiner;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class WordCombinationApiServer {

    private final HttpServer server;

    public WordCombinationApiServer(int port) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.createContext("/api/file", this::handleFile);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    private void handleFile(HttpExchange exchange) throws IOException {
        try {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Method not allowed. Use POST.\n");
                return;
            }

            Map<String, String> queryParams = parseQuery(exchange.getRequestURI());
            int targetLength = parseIntParam(queryParams, "targetLength", CombinationConfig.DEFAULT_TARGET_LENGTH);
            int maxCombinationLength = parseIntParam(
                    queryParams,
                    "maxCombinationLength",
                    CombinationConfig.DEFAULT_MAX_COMBINATION_LENGTH
            );

            CombinationConfig config = new CombinationConfig(targetLength, maxCombinationLength);

            String body = readBody(exchange.getRequestBody());
            List<String> words = Arrays.asList(body.split("\\R", -1));

            WordProvider provider = () -> words;
            CombinationFinder finder = config.maxCombinationLength() == 2
                    ? new TwoWordCombinationFinder(config)
                    : new MultiWordCombinationFinder(config);

            List<String> formatted = finder.findCombinations(provider.loadWords()).stream()
                    .map(WordCombination::format)
                    .toList();

            String responseBody = formatted.isEmpty()
                    ? ""
                    : String.join(System.lineSeparator(), formatted) + System.lineSeparator();

            sendText(exchange, 200, responseBody);
        } catch (IllegalArgumentException ex) {
            sendText(exchange, 400, "Bad request: " + ex.getMessage() + "\n");
        } catch (Exception ex) {
            sendText(exchange, 500, "Internal server error\n");
        }
    }

    private static Map<String, String> parseQuery(URI uri) {
        Map<String, String> params = new HashMap<>();
        String rawQuery = uri.getRawQuery();
        if (rawQuery == null || rawQuery.isBlank()) {
            return params;
        }
        for (String pair : rawQuery.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                params.put(pair.substring(0, idx), pair.substring(idx + 1));
            }
        }
        return params;
    }

    private static int parseIntParam(Map<String, String> params, String key, int defaultValue) {
        String value = params.get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Parameter '" + key + "' must be a valid integer, got: '" + value + "'", ex);
        }
    }

    private static String readBody(InputStream inputStream) throws IOException {
        try (inputStream) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static void sendText(HttpExchange exchange, int statusCode, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        WordCombinationApiServer apiServer = new WordCombinationApiServer(port);
        apiServer.start();
        System.out.println("WordCombination API listening on http://localhost:" + port + "/api/file");
    }
}