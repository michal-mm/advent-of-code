package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D05_1 {

    private static final Pattern TOKEN = Pattern.compile("\\[([^]]+)]");

    sealed interface MicrowaveButton permits
            Append, Multiply, Divide, Replace, Oct, Backspace {
        long apply(long n);
    }

    record Append (int param) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return n == 0 ? param : (n*10L + param);
        }
    }

    record Multiply(int param) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return n * param;
        }
    }

    record Divide(int param) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return n/param;
        }
    }

    record Replace(int paramA, int paramB) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            var source = Long.valueOf(n).toString();
            var replaceFrom = Integer.valueOf(paramA).toString();
            var replaceWith = Integer.valueOf(paramB).toString();

            return Integer.parseInt(source.replaceAll(replaceFrom, replaceWith));
        }
    }

    record Oct() implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return Integer.parseInt(Integer.toOctalString((int) n));
        }
    }

    record Backspace() implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return n / 10;
        }
    }

    @Test
    void testSpec() {
        var input = """
                [9] [*9] [/2] [1->9] [oct] [bksp]
                """;

        var expected = 4268L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main () throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D05_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private long calculatePassword(List<MicrowaveButton> buttons) {
        Set<Long> numbers = new HashSet<>();
        build(buttons, 3, 0, 0L, numbers);

        return numbers.stream().reduce(0L, Long::sum);
    }

    private void build(List<MicrowaveButton> buttons, int maxSize, int depth, long acc, Set<Long> numbers) {
        if (depth > 0) {
            numbers.add(acc);
        }

        if (depth == maxSize) {
            return;
        }

        for (var button : buttons) {
            build(buttons, maxSize, depth+1, button.apply(acc), numbers);
        }
    }

    private List<MicrowaveButton> parseInput(String input) {
        return TOKEN.matcher(input).results()
                .map(matcher -> parse(matcher.group(1)))
                .distinct()
                .toList();
    }

    private MicrowaveButton parse(String input) {
        return switch(input) {
            case "bksp" -> new Backspace();
            case "oct" -> new Oct();
            case String t when t.startsWith("*") -> new Multiply(Integer.parseInt(t.substring(1)));
            case String t when t.startsWith("/") -> new Divide(Integer.parseInt(t.substring(1)));
            case String t when t.contains("->") -> {
                var nums = t.split("->");
                yield new Replace(Integer.parseInt(nums[0]), Integer.parseInt(nums[1]));
            }
            case String t when t.chars().allMatch(Character::isDigit) -> new Append(Integer.parseInt(t));
            default -> throw new IllegalStateException("Unexpected value: " + input);
        };
    }
}
