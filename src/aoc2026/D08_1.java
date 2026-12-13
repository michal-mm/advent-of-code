package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D08_1 {

    private static final Pattern SEED =
            Pattern.compile("^\\s*Seed:\\s*(.+?)\\s*$", Pattern.MULTILINE);
    private static final Pattern START =
            Pattern.compile("^\\s*Password start:\\s*(\\d+)\\s*$", Pattern.MULTILINE);
    private static final Pattern LENGTH =
            Pattern.compile("^\\s*Password length:\\s*(\\d+)\\s*$", Pattern.MULTILINE);

    @Test
    void testSpec() {
        var input = """
                Seed: abcde
                Password start: 60
                Password length: 8
                """;

        var expected = "dceacbed";

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D08_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    String calculatePassword(Input input) {
        StringBuilder combinedStr = new StringBuilder(input.seed);
        int n = 1;
        while (combinedStr.length() < input.passwordStart+input.passwordLength) {
            var start = n-1;
            var suffix = new StringBuilder(combinedStr.substring(start, start+n)).reverse().toString();
            combinedStr.append(suffix);
            n++;
        }

        return combinedStr.substring(input.passwordStart-1, input.passwordStart-1+input.passwordLength);
    }

    Input parseInput(String input) {
        return new Input(
                find(SEED, input, "Seed"),
                Integer.parseInt(find(START, input, "Password start")),
                Integer.parseInt(find(LENGTH, input, "Password length")));
    }

    private static String find(Pattern pattern, String input, String label) {
        Matcher m = pattern.matcher(input);
        if (!m.find()) {
            throw new IllegalArgumentException("Missing or malformed line: " + label);
        }
        return m.group(1);
    }

    record Input(String seed, int passwordStart, int passwordLength){}
}
