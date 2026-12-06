package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D04_2 {

    @Test
    void testSpec() {
        var input = """
                rro??
                ?g
                ?g???
                ??r?????
                ??g?
                ??
                yy?v?o
                ???v
                b?g??
                ?y??v?or
                ????r?o
                ??
                ?????
                ?r??v?r
                """;

        var expected = 16L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main () throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D04_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private long calculatePassword(List<String> barcodes) {
        return barcode(String.join("", barcodes));
    }


    private long barcode(String s) {
        if (s.chars().filter(c -> c != '?').distinct().count() <= 1) {
            return 1L;
        }
        for (int p = 2; p < s.length(); p++) {
            if (periodFits(s, p)) {
                return p;
            }
        }
        return s.length();
    }

    private boolean periodFits(String s, int p) {
        for (int r = 0; r < p; r++) {
            char seen = '?';
            for (int i = r; i < s.length(); i += p) {
                char c = s.charAt(i);
                if (c == '?') continue;
                if (seen == '?') seen = c;
                else if (seen != c) return false;
            }
        }
        return true;
    }


    private List<String> parseInput(String input) {
        return input.lines().toList();
    }
}
