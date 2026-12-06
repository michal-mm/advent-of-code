package aoc2026;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class D04_1 {

    @Test
    void testSpec() {
        var input = """
                rgbrgbrgbr
                ?rv
                o??v???y
                ??bg?v??
                ??b?????
                ???
                """;

        var expected = 16L;

        assertEquals(expected, calculatePassword(parseInput(input)));
    }

    void main () throws IOException {
        var input = Files.readString(Path.of("resources/aoc2026/D04_1_input.txt"));
        IO.println(calculatePassword(parseInput(input)));
    }

    private long calculatePassword(List<String> barcodes) {
        return barcodes.stream()
                .mapToLong(this::barcode)
                .sum();
    }

    private long barcode(String barcode) {
        var uniqueChars = Arrays.stream(barcode.split(""))
                .filter(Predicate.not("?"::equals))
                .collect(Collectors.toSet());
        var anyCharPositions = IntStream.range(0, barcode.length())
                .filter(i -> barcode.charAt(i) == '?')
                .boxed()
                .toList();

        if (uniqueChars.size() <= 1) {
            return 1L;
        }

        if (anyCharPositions.isEmpty()) {
            return minSubstring(barcode);
        } else {
            char[] anyChars = String.join("", uniqueChars).toCharArray();
            var combinations = generate(anyChars, anyCharPositions.size());
            long minSubstring = Long.MAX_VALUE;
            for (var option : combinations) {
                var tmp = barcode.toCharArray();
                int idx = 0 ;
                for (var pos : anyCharPositions) {
                    tmp[pos] = option.charAt(idx);
                    idx++;
                }
                var tmpVal = minSubstring(new String(tmp));
                if (tmpVal < minSubstring) {
                    minSubstring = tmpVal;
                }
            }

            return minSubstring;
        }

    }

    private long minSubstring (String barcode) {
        for (int i=2; i<=barcode.length(); i++) {
            int multipliedBy = barcode.length() / i + 1;
            var generatedStr = barcode.substring(0, i).repeat(multipliedBy);
            if (generatedStr.contains(barcode)) {
                return i;
            }
        }
        return Long.MAX_VALUE;
    }

    static List<String> generate(char[] alphabet, int length) {
        List<String> result = new ArrayList<>();
        build(alphabet, new char[length], 0, result);
        return result;
    }

    private static void build(char[] alphabet, char[] buffer, int pos, List<String> out) {
        if (pos == buffer.length) {
            out.add(new String(buffer));
            return;
        }
        for (char c : alphabet) {
            buffer[pos] = c;
            build(alphabet, buffer, pos + 1, out);
        }
    }

    private List<String> parseInput(String input) {
        return input.lines().toList();
    }
}
