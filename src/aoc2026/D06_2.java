package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D06_2 {

    @Test
    void testSpec() {
        var input = """
                7-8
                6-9,8
                1-4,6
                5-7,6,2
                9-2,4
                3-1
                8-3
                """;

        var expected = "12,22";

        assertEquals(expected, locate(parseInput(input, 11,20, 10,22, 12,20), 7));
    }

    void main () throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D06_1_input.txt"));
//        IO.println(calculatePassword(parseInput(input, 47,30, 29, 59, 56,35), 2026));
        IO.println(locate(parseInput(input, 47,30, 29, 59, 56,35), 2026));
    }

    private String locate(Map<Integer, Light> lights, int id) {
        int s = (int) Math.round(Math.sqrt(lights.size())) - 1;

        var corners = lights.values().stream()
                .filter(l -> l.isConnectedWith.size() == 2).toList();
        var a = corners.get(0);
        var dA = bfsDistances(a);
        var b = corners.stream().filter(c -> dA.get(c) == s).findFirst().orElseThrow();
        var dB = bfsDistances(b);

        Map<Light, Coordinates> local = new HashMap<>();
        for (var l : lights.values()) {
            int i = (dA.get(l) - dB.get(l) + s) / 2;
            int j = (dA.get(l) + dB.get(l) - s) / 2;
            local.put(l, new Coordinates(i, j));
        }

        var l1 = lights.get(1);
        var l2 = lights.get(2);
        var l3 = lights.get(3);
        var target = lights.get(id);

        for (boolean swap : new boolean[]{false, true}) {
            for (int sx : new int[]{1, -1}) {
                for (int sy : new int[]{1, -1}) {
                    // transform a local coordinate by swap/mirror (no translation yet)
                    java.util.function.Function<Coordinates, Coordinates> t = c ->
                            new Coordinates(sx * (swap ? c.y() : c.x()),
                                    sy * (swap ? c.x() : c.y()));

                    var t1 = t.apply(local.get(l1));
                    int ox = l1.x - t1.x();
                    int oy = l1.y - t1.y();

                    boolean ok = true;
                    for (var anchor : List.of(l2, l3)) {
                        var p = t.apply(local.get(anchor));
                        ok &= p.x() + ox == anchor.x && p.y() + oy == anchor.y;
                    }
                    if (ok) {
                        var p = t.apply(local.get(target));
                        return new Coordinates(p.x() + ox, p.y() + oy).asString();
                    }
                }
            }
        }
        return "NO MAPPING FOUND";
    }

    private Map<Light, Integer> bfsDistances(Light from) {
        Map<Light, Integer> dist = new HashMap<>();
        Deque<Light> queue = new ArrayDeque<>();
        dist.put(from, 0);
        queue.add(from);

        while (!queue.isEmpty()) {
            var current = queue.poll();
            int next = dist.get(current) + 1;
            for (var neighbour : current.isConnectedWith) {
                if (dist.putIfAbsent(neighbour, next) == null) {
                    queue.add(neighbour);
                }
            }
        }
        return dist;
    }

    private Map<Integer, Light> parseInput(String input, int x1, int y1, int x2, int y2, int x3, int y3) {
        Map<Integer, Light> lights = new HashMap<>();

        for (var line: input.lines().toList()) {
            var parts = line.split("-");
            var light = lights.computeIfAbsent(Integer.parseInt(parts[0]), Light::new);

            for (var neighbourId: parts[1].split(",")) {
                var neighbour = lights.computeIfAbsent(Integer.parseInt(neighbourId), Light::new);
                light.connectWith(neighbour);
            }
        }
        // initial positions based on spec
        lights.get(1).setCoords(x1,y1);
        lights.get(2).setCoords(x2,y2);
        lights.get(3).setCoords(x3,y3);

        return lights;
    }

    static class Light {
        private final int id;
        private final Set<Light> isConnectedWith;
        private int x;
        private int y;

        Light (int id) {
            this.id = id;
            isConnectedWith = new HashSet<>();
        }

        public Coordinates coords() {
            return new Coordinates(x,y);
        }

        public void setCoords(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public void connectWith(Light l) {
            isConnectedWith.add(l);
            l.isConnectedWith.add(this);
        }

        public void disconnectThemFromMe() {
            isConnectedWith.forEach(l -> l.isConnectedWith.remove(this));
        }

        public boolean isOuter() {
            return isConnectedWith.size() <= 3;
        }

        public int getId() {
            return id;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Light light && id == light.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return Integer.toString(id);
        }
    }

    record Coordinates(int x, int y) {

        int distance(Coordinates to) {
            return Math.abs(x-to.x) + Math.abs(y-to.y);
        }

        public String asString() {
            return x + "," + y;
        }
    }
}
