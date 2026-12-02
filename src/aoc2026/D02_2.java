package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D02_2 {

    public enum Color {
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
                rybryb
                vrvbvg
                groovyyoyo
                roygbvroygbvroygbv
                """;

        long[] expected = {32, 33, 55, 103};

        var programs = parseInput(input);
        for (int i=0; i<programs.size(); i++) {
            assertEquals(expected[i], calculatePassword(programs.get(i)));
        }
    }

    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D02_1_input.txt"));
        parseInput(input).forEach(program -> IO.println(calculatePassword(program)));
    }

    private long calculatePassword(List<Steps> program) {

        var current = Color.RED;
        long result = 0;
        for (var step : program) {
            if (step.steps() == 0) continue;
            result += current.distanceTo(step.c());
            current = step.c();
            result += current.distanceTo(step.c())* (step.steps()-1L) ;
        }
        return result;
    }

    private List<List<Steps>> parseInput(String input) {
        var scanner = new Scanner(input);
        return scanner.tokens()
                .map(this::toSteps)
                .toList();
    }

    private List<Steps> toSteps(String program) {
        var red = new AtomicReference<>(new Steps(Color.RED, 0));
        var orange = new AtomicReference<>(new Steps(Color.ORANGE, 0));
        var yellow = new AtomicReference<>(new Steps(Color.YELLOW, 0));
        var green = new AtomicReference<>(new Steps(Color.GREEN, 0));
        var blue = new AtomicReference<>(new Steps(Color.BLUE, 0));
        var violet = new AtomicReference<>(new Steps(Color.VIOLET, 0));
        program.chars()
                .mapToObj(c -> Color.fromChar((char) c))
                .map(c -> switch(c) {
                    case RED -> red;
                    case ORANGE -> orange;
                    case YELLOW -> yellow;
                    case GREEN -> green;
                    case BLUE -> blue;
                    case VIOLET -> violet;
                })
                .forEach(item -> item.getAndUpdate(s -> new Steps(s.c(), s.steps() + 1)));

        return List.of(red.get(), violet.get(), blue.get(), green.get(), yellow.get(), orange.get());
    }

    public record Steps(Color c, int steps){}
}
