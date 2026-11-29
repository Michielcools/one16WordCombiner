# Word Combination App

A lightweight, dependency-free Java 17+ utility that finds all valid combinations of shorter words forming target words of a specified length (default: 6 letters) from an input word list.

Supports both **CLI execution** and a built-in **HTTP API** (`POST /api/file`), backed by prefix and capacity pruning to process large word lists (4,000+ words) quickly.

---

## Quick Start (Pre-compiled JAR)

Download **`wordCombinationApp.jar`** from the [GitHub Releases](https://github.com/Michielcools/one16WordCombiner/releases/tag/v1.0) page—no compilation required. Requires **Java 17 or higher**.

### 1. Run via CLI

```bash
java -jar wordCombinationApp.jar input/input.txt
```

Specify a custom maximum number of combined words (default is `2`):

```bash
java -jar wordCombinationApp.jar input/input.txt 3
```

### 2. Run as an HTTP API Server

Start the server (default port `8080`):

```bash
java -cp wordCombinationApp.jar wordcombiner.WordCombinationApiServer 8080
```

Send an input file using `curl` and append the results to `output.txt`:

**Linux / macOS / Git Bash:**
```bash
curl --request POST 'http://localhost:8080/api/file?maxCombinationLength=3' \
  --data-binary '@input/input.txt' \
  --header "Content-Type: text/plain" >> output.txt
```

**Windows (`cmd.exe`):**
```cmd
curl.exe --request POST "http://localhost:8080/api/file?maxCombinationLength=3" --data-binary "@input/input.txt" --header "Content-Type: text/plain" >> output.txt
```

> **Note:** Use `--data-binary` (rather than `--data`) so `curl` preserves line breaks between words.

---

## API Reference

* **Endpoint:** `POST /api/file`
* **Headers:** `Content-Type: text/plain`
* **Body:** Raw newline-separated list of words
* **Query Parameters (optional):**
  * `targetLength` — Length of target words to match (default: `6`)
  * `maxCombinationLength` — Maximum number of words allowed per combination (default: `2`)
* **Response:** `200 OK` (`text/plain`), one formatted combination per line (e.g., `foo+bar=foobar`)


