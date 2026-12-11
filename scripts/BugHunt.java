import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Cross-platform runner for the Java track. It is a single Java source file so
 * learners need nothing but a JDK: `java scripts/BugHunt.java list`.
 */
public final class BugHunt {
    private static final Path ROOT = Path.of(System.getProperty("user.dir")).toAbsolutePath();
    private static final Path CHALLENGES = ROOT.resolve("challenges");
    private static final Path STATE_DIR = ROOT.resolve(".bug-hunt");
    private static final String[] LEVELS = {"easy", "medium", "hard"};
    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");

    private BugHunt() {
    }

    private record Challenge(String slug, String title, String level, String testClass, Path dir) {
    }

    private record Result(int total, int fixed, int failed, Map<String, Integer> levelFixed,
                          Map<String, Integer> levelTotal, List<Challenge> challenges,
                          Map<String, String> status) {
    }

    public static void main(String[] args) {
        try {
            String command = args.length == 0 ? "list" : args[0];
            String[] rest = args.length <= 1 ? new String[0] : java.util.Arrays.copyOfRange(args, 1, args.length);
            switch (command) {
                case "list" -> list();
                case "check" -> check(arg(rest, 0, "check requires a challenge slug"));
                case "hint" -> hint(arg(rest, 0, "hint requires a challenge slug"), arg(rest, 1, "1"));
                case "test" -> test();
                case "validate" -> validate();
                case "solution" -> solution(arg(rest, 0, "solution requires a challenge slug"));
                case "result" -> result();
                case "share" -> share();
                case "help", "-h", "--help" -> usage();
                default -> {
                    usage();
                    System.exit(2);
                }
            }
        } catch (Exception error) {
            System.err.println(error.getMessage());
            System.exit(2);
        }
    }

    private static String arg(String[] args, int index, String fallback) {
        if (index < args.length && !args[index].isBlank()) {
            return args[index];
        }
        return fallback;
    }

    private static void usage() {
        System.out.print("""
                Wild Bug Hunt: Java

                Usage:
                  ./scripts/bug-hunt.sh list              (Linux/macOS)
                  scripts\\bug-hunt.cmd list              (Windows)
                  ./scripts/bug-hunt.sh check <slug>
                  ./scripts/bug-hunt.sh hint <slug> [1-3]
                  ./scripts/bug-hunt.sh test
                  ./scripts/bug-hunt.sh validate
                  ./scripts/bug-hunt.sh solution <slug>
                  ./scripts/bug-hunt.sh result
                  ./scripts/bug-hunt.sh share
                """);
    }

    private static List<Challenge> challenges() throws IOException {
        List<Challenge> result = new ArrayList<>();
        try (Stream<Path> paths = Files.list(CHALLENGES)) {
            for (Path dir : paths.filter(Files::isDirectory).sorted().toList()) {
                String json = Files.readString(dir.resolve("challenge.json"), StandardCharsets.UTF_8);
                result.add(new Challenge(
                        dir.getFileName().toString(),
                        field(json, "title"),
                        field(json, "level"),
                        field(json, "testClass"),
                        dir));
            }
        }
        return result;
    }

    private static Challenge challenge(String slug) throws IOException {
        return challenges().stream()
                .filter(candidate -> candidate.slug().equals(slug))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown challenge: " + slug));
    }

    private static String field(String json, String key) {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"")
                .matcher(json);
        return matcher.find() ? matcher.group(1) : "";
    }

    private static String javac() {
        Path candidate = Path.of(System.getProperty("java.home"), "bin", WINDOWS ? "javac.exe" : "javac");
        return Files.isExecutable(candidate) ? candidate.toString() : "javac";
    }

    private static String java() {
        Path candidate = Path.of(System.getProperty("java.home"), "bin", WINDOWS ? "java.exe" : "java");
        return Files.isExecutable(candidate) ? candidate.toString() : "java";
    }

    private static int exec(List<String> command, boolean inherit) throws IOException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(ROOT.toFile());
        if (inherit) {
            builder.inheritIO();
        } else {
            builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            builder.redirectError(ProcessBuilder.Redirect.DISCARD);
        }
        return builder.start().waitFor();
    }

    private static int compile(Challenge challenge) throws IOException, InterruptedException {
        Path build = STATE_DIR.resolve("build").resolve(challenge.slug());
        deleteTree(build);
        Files.createDirectories(build);

        List<Path> sources = new ArrayList<>();
        for (Path root : List.of(ROOT.resolve("shared"), challenge.dir().resolve("src"), challenge.dir().resolve("tests"))) {
            try (Stream<Path> walk = Files.walk(root)) {
                walk.filter(path -> path.toString().endsWith(".java")).sorted().forEach(sources::add);
            }
        }

        List<String> command = new ArrayList<>();
        command.add(javac());
        command.add("--release");
        command.add("21");
        command.add("-d");
        command.add(build.toString());
        sources.forEach(path -> command.add(path.toString()));
        return exec(command, true);
    }

    private static int runChallenge(Challenge challenge, boolean verbose) throws IOException, InterruptedException {
        int compiled = compile(challenge);
        if (compiled != 0) {
            return compiled;
        }
        if (challenge.testClass().isBlank()) {
            System.err.println("missing testClass in " + challenge.slug() + "/challenge.json");
            return 2;
        }
        Path build = STATE_DIR.resolve("build").resolve(challenge.slug());
        return exec(List.of(java(), "-cp", build.toString(), challenge.testClass()), verbose);
    }

    private static void list() throws IOException {
        System.out.println();
        System.out.println("Wild Bug Hunt: Java");
        System.out.println();
        System.out.printf("%-34s %-8s %s%n", "ID", "LEVEL", "TITLE");
        System.out.printf("%-34s %-8s %s%n", "-".repeat(34), "-".repeat(8), "-".repeat(40));
        for (Challenge challenge : challenges()) {
            System.out.printf("%-34s %-8s %s%n", challenge.slug(), challenge.level(), challenge.title());
        }
        System.out.println();
        System.out.println("Run one challenge with: ./scripts/bug-hunt.sh check <slug>");
    }

    private static void check(String slug) throws IOException, InterruptedException {
        Challenge challenge = challenge(slug);
        System.out.println();
        System.out.println("Running " + slug + ": " + challenge.title());
        System.out.println();
        int code = runChallenge(challenge, true);
        if (code != 0) {
            System.exit(code);
        }
    }

    private static List<String> parseHints(Path file) throws IOException {
        List<String> hints = new ArrayList<>();
        StringBuilder current = null;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.startsWith("## Hint ")) {
                if (current != null) {
                    hints.add(current.toString().strip());
                }
                current = new StringBuilder();
            } else if (current != null) {
                current.append(line).append('\n');
            }
        }
        if (current != null) {
            hints.add(current.toString().strip());
        }
        return hints;
    }

    private static void hint(String slug, String rawNumber) throws IOException {
        Challenge challenge = challenge(slug);
        int number;
        try {
            number = Integer.parseInt(rawNumber);
        } catch (NumberFormatException error) {
            number = 1;
        }
        List<String> hints = parseHints(challenge.dir().resolve("hints.md"));
        if (number < 1 || number > hints.size()) {
            System.out.println("Hint must be between 1 and " + hints.size() + ".");
            return;
        }
        System.out.println();
        System.out.println(slug + " - Hint " + number + "/" + hints.size());
        System.out.println();
        System.out.println(hints.get(number - 1));
    }

    private static Result runAll() throws IOException, InterruptedException {
        List<Challenge> all = challenges();
        Map<String, Integer> fixedByLevel = new LinkedHashMap<>();
        Map<String, Integer> totalByLevel = new LinkedHashMap<>();
        for (String level : LEVELS) {
            fixedByLevel.put(level, 0);
            totalByLevel.put(level, 0);
        }
        Map<String, String> status = new LinkedHashMap<>();
        int fixed = 0;
        int failed = 0;
        for (Challenge challenge : all) {
            totalByLevel.merge(challenge.level(), 1, Integer::sum);
            int code = runChallenge(challenge, false);
            if (code == 0) {
                fixed++;
                fixedByLevel.merge(challenge.level(), 1, Integer::sum);
                status.put(challenge.slug(), "passed");
            } else {
                failed++;
                status.put(challenge.slug(), "failed");
            }
        }
        return new Result(all.size(), fixed, failed, fixedByLevel, totalByLevel, all, status);
    }

    private static void test() throws IOException, InterruptedException {
        List<Challenge> all = challenges();
        int passed = 0;
        for (Challenge challenge : all) {
            int code = runChallenge(challenge, false);
            if (code == 0) {
                passed++;
                System.out.println("PASS " + challenge.slug());
            } else {
                System.out.println("FAIL " + challenge.slug());
            }
        }
        System.out.println();
        System.out.println(passed + "/" + all.size() + " challenges passed.");
        if (passed != all.size()) {
            System.out.println("A fresh checkout is expected to have failing challenges.");
            System.exit(1);
        }
    }

    private static String levelLine(Result result) {
        return "Easy " + result.levelFixed().get("easy") + "/" + result.levelTotal().get("easy")
                + " · Medium " + result.levelFixed().get("medium") + "/" + result.levelTotal().get("medium")
                + " · Hard " + result.levelFixed().get("hard") + "/" + result.levelTotal().get("hard");
    }

    private static void result() throws IOException, InterruptedException {
        Result result = runAll();
        Files.createDirectories(STATE_DIR);
        String json = renderJson(result);
        Files.writeString(STATE_DIR.resolve("result.json"), json, StandardCharsets.UTF_8);
        Files.writeString(STATE_DIR.resolve("result.md"), renderMarkdown(result), StandardCharsets.UTF_8);
        Files.writeString(STATE_DIR.resolve("result.svg"), renderSvg(result), StandardCharsets.UTF_8);
        System.out.println();
        System.out.println("Result written:");
        System.out.println();
        System.out.println("  .bug-hunt/result.json");
        System.out.println("  .bug-hunt/result.md");
        System.out.println("  .bug-hunt/result.svg");
        System.out.println();
        System.out.println(result.fixed() + "/" + result.total() + " fixed.");
    }

    private static void share() throws IOException, InterruptedException {
        Result result = runAll();
        System.out.println();
        System.out.println("Wild Bug Hunt");
        System.out.println(result.fixed() + "/" + result.total() + " fixed");
        System.out.println(levelLine(result));
    }

    private static void validate() throws IOException {
        List<Challenge> all = challenges();
        List<String> problems = new ArrayList<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String level : LEVELS) {
            counts.put(level, 0);
        }
        if (all.size() != 9) {
            problems.add("expected 9 challenges, found " + all.size());
        }
        for (Challenge challenge : all) {
            Path dir = challenge.dir();
            if (!challenge.slug().equals(field(Files.readString(dir.resolve("challenge.json")), "id"))) {
                problems.add(challenge.slug() + ": challenge.json id must match the folder");
            }
            if (!counts.containsKey(challenge.level())) {
                problems.add(challenge.slug() + ": invalid level");
            } else {
                counts.merge(challenge.level(), 1, Integer::sum);
            }
            for (String name : List.of("README.md", "README.de.md", "hints.md", "challenge.json")) {
                if (!Files.exists(dir.resolve(name))) {
                    problems.add(challenge.slug() + ": missing " + name);
                }
            }
            if (!Files.isDirectory(dir.resolve("src"))) {
                problems.add(challenge.slug() + ": missing src/");
            }
            try (Stream<Path> tests = Files.walk(dir.resolve("tests"))) {
                if (tests.noneMatch(path -> path.toString().endsWith("Test.java"))) {
                    problems.add(challenge.slug() + ": missing Java test classes");
                }
            }
            if (challenge.testClass().isBlank()) {
                problems.add(challenge.slug() + ": missing testClass");
            }
            if (parseHints(dir.resolve("hints.md")).size() != 3) {
                problems.add(challenge.slug() + ": expected exactly 3 hints");
            }
            for (String name : List.of("README.md", "README.de.md")) {
                String text = Files.readString(dir.resolve(name), StandardCharsets.UTF_8);
                if (!text.contains("bug-hunt.sh check " + challenge.slug())) {
                    problems.add(challenge.slug() + ": " + name + " must name the run command");
                }
            }
        }
        for (String level : LEVELS) {
            if (counts.get(level) != 3) {
                problems.add(level + ": expected 3 challenges, found " + counts.get(level));
            }
        }
        if (!problems.isEmpty()) {
            System.err.println("Challenge validation failed:");
            problems.forEach(problem -> System.err.println("- " + problem));
            System.exit(1);
        }
        System.out.println("Challenge validation passed: 9 challenges (3 easy, 3 medium, 3 hard).");
    }

    private static void solution(String slug) throws IOException {
        Challenge challenge = challenge(slug);
        Path target = challenge.dir().resolve("SOLUTION.md");
        if (Files.exists(target)) {
            System.out.println(target + " already exists.");
            return;
        }
        String template = Files.readString(ROOT.resolve("docs/solution-template.md"), StandardCharsets.UTF_8)
                .replace("{{id}}", slug)
                .replace("{{title}}", challenge.title())
                .replace("{{level}}", challenge.level());
        Files.writeString(target, template, StandardCharsets.UTF_8);
        System.out.println("Created " + ROOT.relativize(target) + ". Fill it in and commit it in your fork.");
    }

    private static String renderJson(Result result) {
        Instant now = Instant.now();
        StringBuilder out = new StringBuilder();
        out.append("{\n  \"schemaVersion\": 1,\n  \"product\": \"Wild Bug Hunt\",\n");
        out.append("  \"generatedAt\": \"").append(now).append("\",\n");
        out.append("  \"totals\": {\"challenges\": ").append(result.total())
                .append(", \"fixed\": ").append(result.fixed())
                .append(", \"failed\": ").append(result.failed())
                .append(", \"notStarted\": 0, \"hintsUsed\": 0},\n");
        out.append("  \"levels\": {\n");
        out.append("    \"easy\": {\"fixed\": ").append(result.levelFixed().get("easy"))
                .append(", \"total\": ").append(result.levelTotal().get("easy")).append("},\n");
        out.append("    \"medium\": {\"fixed\": ").append(result.levelFixed().get("medium"))
                .append(", \"total\": ").append(result.levelTotal().get("medium")).append("},\n");
        out.append("    \"hard\": {\"fixed\": ").append(result.levelFixed().get("hard"))
                .append(", \"total\": ").append(result.levelTotal().get("hard")).append("}\n");
        out.append("  },\n  \"challenges\": [\n");
        for (int index = 0; index < result.challenges().size(); index++) {
            Challenge challenge = result.challenges().get(index);
            out.append("    {\"id\": \"").append(escape(challenge.slug()))
                    .append("\", \"title\": \"").append(escape(challenge.title()))
                    .append("\", \"level\": \"").append(escape(challenge.level()))
                    .append("\", \"status\": \"").append(result.status().get(challenge.slug()))
                    .append("\", \"hintsUsed\": 0, \"attempts\": 0, \"elapsedMs\": null}");
            out.append(index + 1 == result.challenges().size() ? "\n" : ",\n");
        }
        out.append("  ]\n}\n");
        return out.toString();
    }

    private static String renderMarkdown(Result result) {
        StringBuilder out = new StringBuilder();
        out.append("# Wild Bug Hunt: Java\n\n");
        out.append(result.fixed()).append('/').append(result.total()).append(" fixed\n\n");
        out.append(levelLine(result)).append("\n\n");
        out.append("| Challenge | Level | Status |\n| --- | --- | --- |\n");
        for (Challenge challenge : result.challenges()) {
            out.append("| ").append(challenge.title()).append(" | ").append(challenge.level())
                    .append(" | ").append(result.status().get(challenge.slug())).append(" |\n");
        }
        return out.toString();
    }

    private static String renderSvg(Result result) {
        return """
                <svg xmlns="http://www.w3.org/2000/svg" width="640" height="176" viewBox="0 0 640 176" role="img" aria-label="Wild Bug Hunt: %d/%d fixed">
                  <rect width="640" height="176" rx="14" fill="#0b0b0d"/>
                  <rect x="24" y="24" width="592" height="128" rx="10" fill="#111114" stroke="#2a2a31"/>
                  <text x="48" y="60" fill="#f4512b" font-family="Arial, Helvetica, sans-serif" font-size="14" font-weight="700" letter-spacing="2">WILD BUG HUNT</text>
                  <text x="48" y="106" fill="#f5f5f5" font-family="Arial, Helvetica, sans-serif" font-size="32" font-weight="700">%d/%d fixed</text>
                  <text x="48" y="128" fill="#a4a4ad" font-family="Arial, Helvetica, sans-serif" font-size="13">%s</text>
                </svg>
                """.formatted(result.fixed(), result.total(), result.fixed(), result.total(), escapeXml(levelLine(result)));
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }
}
