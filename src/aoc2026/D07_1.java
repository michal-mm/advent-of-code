package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D07_1 {

    private static final String NAME = "([A-Z]+)";
    private static final String INT = "([+-]?\\d+)";

    private static final Pattern ABSOLUTE =
            Pattern.compile("^" + NAME + " is at " + INT + "," + INT + "$");
    private static final Pattern RELATIVE =
            Pattern.compile("^" + NAME + " is " + INT + "," + INT + " from " + NAME + "$");
    private static final Pattern BETWEEN =
            Pattern.compile("^" + NAME + " is between " + NAME + " and " + NAME + "$");

    @Test
    void testSpec() {
        var input = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
                """;

        var expected = "10185,13797";

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D07_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private String calculatePassword(Queue<Position> queue) {
        Map<String, Point> knownPositions = new HashMap<>();

        while (!queue.isEmpty()) {
            var item = queue.poll();
            if (!item.calculatePosition(knownPositions)) {
                queue.add(item);
                continue;
            }
            if ("SHOVEL".equals(item.getSource())) {
                return knownPositions.get("SHOVEL").asString();
            }
        }

        return "NO,RESULT";
    }

    private Queue<Position> parseInput(String input) {
        return input.lines()
                .map(this::parseLine)
                .collect(Collectors.toCollection(ArrayDeque::new));
    }

    private Position parseLine(String line) {
        return tryAbsolute(line)
                .or(() -> tryRelative(line))
                .or(() -> tryBetween(line))
                .orElseThrow(() -> new IllegalArgumentException("Unparsable line: " + line));
    }

    Optional<Position> tryAbsolute(String line) {
        var matcher = ABSOLUTE.matcher(line);
        return matcher.matches() ?
                Optional.of(
                        new PositionAt(
                                matcher.group(1),
                                Integer.parseInt(matcher.group(2)),
                                Integer.parseInt(matcher.group(3))))
                : Optional.empty();
    }

    Optional<Position> tryRelative(String line) {
        var matcher = RELATIVE.matcher(line);
        return matcher.matches() ?
                Optional.of(
                        new PositionFrom(
                                matcher.group(1),
                                Integer.parseInt(matcher.group(2)),
                                Integer.parseInt(matcher.group(3)),
                                matcher.group(4)))
                : Optional.empty();
    }

    Optional<Position> tryBetween(String line) {
        var matcher = BETWEEN.matcher(line);
        return matcher.matches() ?
                Optional.of(
                        new PositionBetween(
                                matcher.group(1),
                                matcher.group(2),
                                matcher.group(3)))
                : Optional.empty();
    }

    record Point(int x, int y){
        public String asString() {
            return x + "," + y;
        }
    }

    sealed interface Position permits PositionAt, PositionBetween, PositionFrom {
        boolean calculatePosition(Map<String, Point> knownPositions);
        String getSource();
    }

    record PositionAt(String source, int x, int y) implements Position {
        @Override
        public boolean calculatePosition(Map<String, Point> knownPositions) {
            knownPositions.put(source, new Point(x,y));
            return true;
        }

        @Override
        public String getSource() {
            return source;
        }
    }

    record PositionFrom(String source, int x, int y, String from) implements Position {
        @Override
        public boolean calculatePosition(Map<String, Point> knownPositions) {
            var base = knownPositions.get(from);
            if (base == null) {
                return false;
            }
            knownPositions.put(source, new Point(base.x+x, base.y+y));
            return true;
        }

        @Override
        public String getSource() {
            return source;
        }
    }

    record PositionBetween(String source, String p1, String p2) implements Position {
        @Override
        public boolean calculatePosition(Map<String, Point> knownPositions) {
            var baseP1 = knownPositions.get(p1);
            var baseP2 = knownPositions.get(p2);

            if (baseP1 == null || baseP2 == null) {
                return false;
            }
            knownPositions.put(source, new Point((baseP1.x + baseP2.x)/2, (baseP1.y + baseP2.y)/2));
            return true;
        }

        @Override
        public String getSource() {
            return source;
        }
    }
}
