package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D03_1 {

    @Test
    void testSpec1() {
        var input = """
                #...#
                .....
                .....
                .....
                #...#
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec2() {
        var input = """
                .#..#
                .....
                .....
                .#..#
                .....
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec3() {
        var input = """
                .....
                .....
                .##..
                .##..
                .....
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec4() {
        var input = """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec5() {
        var input = """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec6() {
        var input = """
                .##..
                .##.#
                .....
                #.##.
                ..##.
                """;

        var expected = 2L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec7() {
        var input = """
                .##..
                .##.#
                .....
                #.##.
                ..##.
                """;

        var expected = 2L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec8() {
        var input = """
                #####
                #####
                #####
                #####
                #####
                """;

        var expected = 30L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D03_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private long calculatePassword(char[][] map) {
        var rows = map.length;
        var cols = map[0].length;

        var result = 0L;

        for (int i=0; i<rows-1; i++) {
            for(int j=0; j<cols-1; j++) {
                if (map[i][j] == '#') {
                    result += calculateSquaresFromPos(i, j, map);
                }
            }
        }

        return result;
    }

    private long calculateSquaresFromPos(int x, int y, char[][] map) {
        var rows = map.length;
        var cols = map[0].length;
        var range = Math.min(rows-x, cols-y);
        var result = 0L;

        for (int i=1; i<range; i++) {
            result += isSquare(x, y, x+i, y+i, map);
        }

        return result;
    }

    long isSquare(int x0, int y0, int x1, int y1, char[][] map) {
        return map[x0][y0] == '#' && map[x1][y0] == '#' &&
        map[x0][y1] == '#' && map[x1][y1] == '#' ? 1L : 0L;
    }

    private char[][] parseInput(String input) {
        return input.lines()
                .map(String::toCharArray)
                .toArray(char[][]::new);
    }
}
