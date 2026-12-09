package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D06_1 {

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

        var expected = 6;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main () throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D06_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private int calculatePassword(Set<Light> lights) {

        Set<Light> outers = new HashSet<>();
        Set<Light> inners = new HashSet<>();

        for (var light: lights) {
            if (light.isOuter()) {
                 outers.add(light);
            } else {
                inners.add(light);
            }
        }

        outers.forEach(Light::disconnectThemFromMe);

        return inners.size() == 1
                ? inners.stream().map(Light::getId).findFirst().orElse(0)
                : calculatePassword(inners);

    }

    private Set<Light> parseInput(String input) {
        Map<Integer, Light> lights = new HashMap<>();

        for (var line: input.lines().toList()) {
            var parts = line.split("-");
            var light = lights.computeIfAbsent(Integer.parseInt(parts[0]), Light::new);

            for (var neighbourId: parts[1].split(",")) {
                var neighbour = lights.computeIfAbsent(Integer.parseInt(neighbourId), Light::new);
                light.connectWith(neighbour);
            }
        }

        return new HashSet<>(lights.values());
    }

    static class Light {
        private final int id;
        private final Set<Light> isConnectedWith;

        Light (int id) {
            this.id = id;
            isConnectedWith = new HashSet<>();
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

}
