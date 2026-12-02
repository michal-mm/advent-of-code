package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D02_1 {

    enum Color {
        RED(0), ORANGE(1), YELLOW(2), GREEN(3), BLUE(4), VIOLET(5);
        final int value;

        Color(int i) {
            this.value = i;
        }

        int distanceTo(Color c) {
            return (c.value - this.value + 5) % 6 + 1;
        }

        static Color fromChar(char c) {
            return switch (c) {
                case 'r' -> RED;
                case 'o' -> ORANGE;
                case 'y' -> YELLOW;
                case 'g' -> GREEN;
                case 'b' -> BLUE;
                case 'v' -> VIOLET;
                default -> throw new IllegalStateException("Unexpected value: " + c);
            };
        }
    }


    @Test
    public void testSpec() {
        var input = """
                obbvb
                roygbv
                vbgyor
                vvvvvv
                """;

        long[] expected = {16, 11, 30, 35};

        var programs = parseInput(input);
        for (int i=0; i<programs.size(); i++) {
            assertEquals(expected[i], calculatePassword(programs.get(i)));
        }
    }

    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D02_1_input.txt"));
        parseInput(input).forEach(program -> IO.println(calculatePassword(program)));
    }

    private long calculatePassword(List<Color> program) {
        var current = Color.RED;
        long result = 0;
        for (var c : program) {
            result += current.distanceTo(c);
            current = c;
        }
        return result;
    }

    private List<List<Color>> parseInput(String input) {
        var scanner = new Scanner(input);
        return scanner.tokens()
                .map(str -> str.chars().mapToObj(c -> Color.fromChar((char) c)).toList())
                .toList();
    }
}
