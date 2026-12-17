package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D08_2 {

    private static final Pattern SEED =
            Pattern.compile("^\\s*Seed:\\s*(.+?)\\s*$", Pattern.MULTILINE);
    private static final Pattern START =
            Pattern.compile("^\\s*Password start:\\s*(\\d+)\\s*$", Pattern.MULTILINE);
    private static final Pattern LENGTH =
            Pattern.compile("^\\s*Password length:\\s*(\\d+)\\s*$", Pattern.MULTILINE);

    static final long OFFSET = 100_000_000_000_000L;

    @Test
    void testSpec() {
        var input = """
                Seed: abcde
                Password start: 60
                Password length: 8
                """;

        var expected = "edebcaac";

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D08_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    String calculatePassword(Input input) {
        StringBuilder sb = new StringBuilder();
        long start = input.passwordStart() + OFFSET;
        for (int i = 0; i < input.passwordLength(); i++) {
            sb.append(charAt(input.seed(), start + i));
        }
        return sb.toString();
    }

    Input parseInput(String input) {
        return new Input(
                find(SEED, input, "Seed"),
                Long.parseLong(find(START, input, "Password start")),
                Integer.parseInt(find(LENGTH, input, "Password length")));
    }

    // p is 1-indexed
    char charAt(String seed, long p) {
        long len = seed.length();

        while (p > len) {
            // smallest step n such that the string after step n reaches p
            long lo = 1, hi = 1_000_000_000L;
            while (lo < hi) {
                long mid = (lo + hi) >>> 1;
                if (len + mid * (mid + 1) / 2 >= p) hi = mid;
                else lo = mid + 1;
            }
            long n = lo;

            long lengthBefore = len + n * (n - 1) / 2;
            long k = p - lengthBefore - 1;   // 0-based offset inside step n's block
            p = 2 * n - 1 - k;               // mirrored position in the source window
        }

        return seed.charAt((int) p - 1);
    }


    private static String find(Pattern pattern, String input, String label) {
        Matcher m = pattern.matcher(input);
        if (!m.find()) {
            throw new IllegalArgumentException("Missing or malformed line: " + label);
        }
        return m.group(1);
    }

    record Input(String seed, long passwordStart, int passwordLength){}
}
