package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static aoc2026.D09_1.TileType.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class D09_1 {

    @Test
    void testSpec1() {
        var input = """
                F-7
                |#|
                L.J
                """;

        var expected = 50104L;
        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    @Test
    void testSpec2() {
        var input = """
                ..........
                .|.F..|...
                ..|....-..
                ...L.F-..J
                L...#...-.
                .....-...|
                ..7#L..|..
                |.........
                ..||..-.-.
                ..........
                """;

        var expected = 1853455L;
        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main() throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D09_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    long calculatePassword(Input input) {
        var tiles = input.tiles;
        var damaged = input.damaged;

        boolean changed;
        do {
            changed = false;
            for (var position : damaged) {
                changed |= narrow(tiles, position);
            }
        } while (changed);

        long result = 0L;
        for (var row : tiles) {
            for (var tile : row) {
                result += tile.printTime();
            }
        }
        return result;
    }

    // removes candidates that can't fit; fixes the tile when one remains
    boolean narrow(Tile[][] tiles, Coordinates position) {
        var tile = tiles[position.x][position.y];
        if (tile.tileType != DAMAGED) return false;

        boolean changed = tile.candidates.removeIf(type -> !fits(tiles, position, type));
        if (tile.candidates.size() == 1) {
            tile.tileType = tile.candidates.iterator().next();
        }
        return changed;
    }

    private boolean fits(Tile[][] tiles, Coordinates position, TileType type) {
        return Arrays.stream(Side.values()).allMatch(side -> {
            boolean open = type.isOpen(side);
            int x = position.x + side.dx;
            int y = position.y + side.dy;
            boolean inside = x >= 0 && x < tiles.length && y >= 0 && y < tiles[x].length;
            if (!inside) return !open; // grid edge behaves like an obstacle
            return tiles[x][y].candidates.stream()
                    .anyMatch(n -> n.isOpen(side.opposite()) == open);
        });
    }

    Input parseInput(String inputStr) {
        var lines = inputStr.lines().toList();
        Tile[][] tiles = new Tile[lines.size()][lines.getFirst().length()];
        Set<Coordinates> damaged = new HashSet<>();

        for (int i=0; i<lines.size(); i++) {
            for (int j=0; j<lines.get(i).length(); j++) {
                var coord = new Coordinates(i,j);
                TileType type = switch (lines.get(i).charAt(j)) {
                    case '.' -> DAMAGED;
                    case '#' -> OBSTACLE;
                    case '|' -> UP_DOWN;
                    case '-' -> LEFT_RIGHT;
                    case 'F' -> BOTTOM_RIGHT;
                    case '7' -> LEFT_BOTTOM;
                    case 'L' -> UP_RIGHT;
                    case 'J' -> LEFT_UP;
                    default -> throw new IllegalStateException("Unexpected value: " + lines.get(i).charAt(j));
                };
                tiles[i][j] = new Tile(coord, type);
                if (type == DAMAGED) {
                    damaged.add(coord);
                }
            }
        }

        return new Input(tiles, damaged);
    }

    record Input (Tile[][] tiles, Set<Coordinates> damaged){}

    enum Side {
        UP(-1, 0), RIGHT(0, 1), DOWN(1, 0), LEFT(0, -1);

        final int dx, dy;
        Side(int dx, int dy) { this.dx = dx; this.dy = dy; }

        Side opposite() { return values()[(ordinal() + 2) % 4]; }
    }

    public enum TileType {
        UP_DOWN(Side.UP, Side.DOWN),
        UP_RIGHT(Side.UP, Side.RIGHT),
        BOTTOM_RIGHT(Side.DOWN, Side.RIGHT),
        LEFT_BOTTOM(Side.LEFT, Side.DOWN),
        LEFT_UP(Side.LEFT, Side.UP),
        LEFT_RIGHT(Side.LEFT, Side.RIGHT),
        // ... other pipe types
        DAMAGED,
        OBSTACLE;

        private final Set<Side> openSides;

        TileType(Side... sides) {
            this.openSides = sides.length == 0 ? Set.of() : EnumSet.copyOf(List.of(sides));
        }

        boolean isOpen(Side side) { return openSides.contains(side); }
    }

    record Coordinates(int x, int y){}

    static class Tile {
        private final Coordinates coordinates;
        private TileType tileType;
        private final Set<TileType> candidates;

        Tile(Coordinates coords, TileType type) {
            this.coordinates = coords;
            this.tileType = type;
            this.candidates = type == DAMAGED
                    ? EnumSet.of(UP_DOWN, LEFT_RIGHT, UP_RIGHT, BOTTOM_RIGHT, LEFT_BOTTOM, LEFT_UP)
                    : EnumSet.of(type);
        }

        public long positionFactor () {
            return 1L + coordinates.x + 1000L*coordinates.y;
        }

        public long printTime () {
            return positionFactor() * switch (tileType) {
                case UP_DOWN -> 2L;
                case LEFT_RIGHT -> 3L;
                case BOTTOM_RIGHT -> 5L;
                case LEFT_BOTTOM -> 7L;
                case UP_RIGHT -> 11L;
                case LEFT_UP -> 13L;
                case OBSTACLE, DAMAGED -> 0L;
            };
        }
    }
}
