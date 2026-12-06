package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D03_2 {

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
                .#...
                ....#
                .....
                #....
                ...#.
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec3() {
        var input = """
                ..#..
                .....
                #...#
                .....
                ..#..
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec4() {
        var input = """
                ....#..
                .......
                #......
                .......
                ......#
                .......
                ..#....
                """;

        var expected = 1L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec5() {
        var input = """
                #..#..#
                .......
                .......
                #..#..#
                .......
                .......
                #..#..#
                """;

        var expected = 6L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec6() {
        var input = """
                ..#....
                ....#..
                .#....#
                ...#...
                #....#.
                ..#....
                ....#..
                """;

        var expected = 6L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec7() {
        var input = """
                #.###
                .##.#
                ##.##
                .#.#.
                .##.#
                """;

        var expected = 5L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec8() {
        var input = """
                #######
                #######
                #######
                #######
                #######
                #######
                #######
                """;

        var expected = 196L;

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

        for (int i=0; i<rows; i++) {
            for(int j=0; j<cols; j++) {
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
        var result = 0L;

        for (int i=1; i<rows-x; i++) {
            for (int j=0; j<cols-y; j++) {
                result += isSquare(x, y, i, j, map);
            }
        }
        return result;
    }

    long isSquare(int x, int y, int i, int j, char[][] map) {
        // (x,y) -> (x+i, y+j) -> (x+i-j, y+j+i), (x-j, y+i)
        return isPoint(x, y, map) &&
                isPoint(x+i, y+j, map) &&
                isPoint(x+i-j, y+j+i, map) &&
                isPoint(x-j, y+i, map) ? 1L : 0L;
    }

    boolean isPoint(int x, int y, char[][] map) {
        return 0 <= x && x < map.length && 0 <= y && y < map[x].length && map[x][y] == '#';
    }

    private char[][] parseInput(String input) {
        return input.lines()
                .map(String::toCharArray)
                .toArray(char[][]::new);
    }
}
