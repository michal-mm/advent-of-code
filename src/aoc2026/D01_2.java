package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D01_2 {

    @Test
    public void testSpec() {
        var input = """
                57
                57
                55
                57
                76
                78
                57
                45
                43
                78
                43
                76
                43
                78
                57
                45
                57
                76
                43
                43
                76
                """;

        long expected = 193050;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }


    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D01_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private long calculatePassword(List<Integer> numbers) {
        return numbers.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(3)
                .mapToLong(Map.Entry::getKey)
                .reduce(1L, Math::multiplyExact);
    }

    private List<Integer> parseInput(String input) {
        var scanner = new Scanner(input);
        return scanner.tokens()
                .map(Integer::parseInt)
                .toList();
    }
}
