package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D05_2 {

    private static final Pattern TOKEN = Pattern.compile("\\[([^]]+)]");

    sealed interface MicrowaveButton permits
            Append, Multiply, Divide, Replace, Oct, Backspace {
        long apply(long n);

        default long verify(long original, long calculated) {
            return calculated >= 10_000 ? original : calculated;
        }
    }

    record Append (int param) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return verify(n, n*10L + param);
        }
    }

    record Multiply(int param) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return verify(n, n * param);
        }
    }

    record Divide(int param) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return verify(n, n/param);
        }
    }

    record Replace(int paramA, int paramB) implements MicrowaveButton {
        @Override
        public long apply(long n) {
            var source = Long.valueOf(n).toString();
            var replaceFrom = Integer.valueOf(paramA).toString();
            var replaceWith = Integer.valueOf(paramB).toString();

            return verify(n, Integer.parseInt(source.replaceAll(replaceFrom, replaceWith)));
        }
    }

    record Oct() implements MicrowaveButton {
        @Override
        public long apply(long n) {
            return verify(n, Long.parseLong(Integer.toOctalString((int) n)));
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

        var expected = 35332647L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main () throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D05_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private long calculatePassword(List<MicrowaveButton> buttons) {
        Set<Long> numbers = new HashSet<>();
        Queue<Long> processed = new LinkedList<>();
        processed.add(0L);

        while(!processed.isEmpty()) {
            var number = processed.poll();
            buttons.stream()
                    .map(button -> button.apply(number))
                    .filter(Predicate.not(numbers::contains))
                    .forEach(n -> {
                        numbers.add(n);
                        processed.add(n);
                    });
        }
        return numbers.stream().reduce(0L, Long::sum);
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
