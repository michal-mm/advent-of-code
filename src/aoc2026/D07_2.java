package aoc2026;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

public class D07_2 {

    private static final String NAME = "([A-Z]+)";
    private static final String INT = "([+-]?\\d+)";

    private static final Pattern ABSOLUTE =
            Pattern.compile("^" + NAME + " is at " + INT + "," + INT + "$");
    private static final Pattern RELATIVE =
            Pattern.compile("^" + NAME + " is " + INT + "," + INT + " from " + NAME + "$");
    private static final Pattern BETWEEN =
            Pattern.compile("^" + NAME + " is between " + NAME + " and " + NAME + "$");

    public static void main(String[] args) throws IOException {
        var input = Files.readString(Path.of(args.length > 0 ? args[0] : "resources/aoc2026/D07_1_input.txt"));
        solve(input, "X");
    }

    /**
     * Treat every line as a linear equation relating named points' coordinates.
     * "at"      ->  name          = (x, y)
     * "from"    ->  name - base   = (dx, dy)
     * "between" ->  2*name - p1 - p2 = (0, 0)
     *
     * The variable coefficients are identical for the x-system and y-system -
     * only the right-hand side constants differ - so we solve both in one pass
     * by carrying two RHS columns through the same Gaussian elimination.
     */
    public static void solve(String input, String target) {
        List<Equation> equations = new ArrayList<>();
        Map<String, Integer> varIndex = new LinkedHashMap<>();

        for (String line : input.lines().toList()) {
            if (line.isBlank()) continue;
            equations.add(parseLine(line, varIndex));
        }

        int numVars = varIndex.size();
        int numEqs = equations.size();

        // augmented matrix: numVars coefficient columns + 2 RHS columns (x, y)
        Fraction[][] m = new Fraction[numEqs][numVars + 2];
        for (Fraction[] row : m) Arrays.fill(row, Fraction.ZERO);

        for (int r = 0; r < numEqs; r++) {
            Equation eq = equations.get(r);
            for (var e : eq.coeffs.entrySet()) {
                m[r][varIndex.get(e.getKey())] = Fraction.of(e.getValue());
            }
            m[r][numVars] = Fraction.of(eq.rhsX);
            m[r][numVars + 1] = Fraction.of(eq.rhsY);
        }

        int[] pivotColOfRow = reduceToRREF(m, numVars);

        int targetCol = varIndex.getOrDefault(target, -1);
        if (targetCol == -1) {
            System.out.println(target + " never appears in any equation.");
            return;
        }

        // find the row whose pivot is targetCol
        int targetRow = -1;
        for (int r = 0; r < pivotColOfRow.length; r++) {
            if (pivotColOfRow[r] == targetCol) {
                targetRow = r;
                break;
            }
        }

        if (targetRow == -1) {
            System.out.println(target + " has no pivot row - it's a free variable, not uniquely determined.");
            return;
        }

        // Check the row is "clean": zero everywhere except the pivot column and RHS.
        // If anything else is nonzero, the variable still depends on free variables.
        Fraction[] row = m[targetRow];
        for (int c = 0; c < numVars; c++) {
            if (c != targetCol && !row[c].isZero()) {
                System.out.println(target + " is not fully determined - depends on at least one free variable.");
                return;
            }
        }

        Fraction x = row[numVars];
        Fraction y = row[numVars + 1];
        System.out.println(target + " = " + x + "," + y);
    }

    /** Reduce to reduced row echelon form in place. Returns pivot column index for each row (-1 if none). */
    static int[] reduceToRREF(Fraction[][] m, int numVars) {
        int rows = m.length;
        int[] pivotColOfRow = new int[rows];
        Arrays.fill(pivotColOfRow, -1);

        int pivotRow = 0;
        for (int col = 0; col < numVars && pivotRow < rows; col++) {
            // find a row at or below pivotRow with nonzero entry in this column
            int sel = -1;
            for (int r = pivotRow; r < rows; r++) {
                if (!m[r][col].isZero()) { sel = r; break; }
            }
            if (sel == -1) continue; // no pivot in this column

            Fraction[] tmp = m[sel]; m[sel] = m[pivotRow]; m[pivotRow] = tmp;

            // normalize pivot row so pivot entry is 1
            Fraction pivotVal = m[pivotRow][col];
            for (int c = 0; c < m[pivotRow].length; c++) {
                m[pivotRow][c] = m[pivotRow][c].div(pivotVal);
            }

            // eliminate this column from every other row (full RREF, not just below)
            for (int r = 0; r < rows; r++) {
                if (r == pivotRow) continue;
                Fraction factor = m[r][col];
                if (factor.isZero()) continue;
                for (int c = 0; c < m[r].length; c++) {
                    m[r][c] = m[r][c].sub(factor.mul(m[pivotRow][c]));
                }
            }

            pivotColOfRow[pivotRow] = col;
            pivotRow++;
        }
        return pivotColOfRow;
    }

    static Equation parseLine(String line, Map<String, Integer> varIndex) {
        var m = ABSOLUTE.matcher(line);
        if (m.matches()) {
            String name = m.group(1);
            register(name, varIndex);
            Map<String, Integer> coeffs = new LinkedHashMap<>();
            coeffs.put(name, 1);
            return new Equation(coeffs, Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
        }
        m = RELATIVE.matcher(line);
        if (m.matches()) {
            String name = m.group(1), base = m.group(4);
            register(name, varIndex); register(base, varIndex);
            Map<String, Integer> coeffs = new LinkedHashMap<>();
            coeffs.put(name, 1);
            coeffs.merge(base, -1, Integer::sum);
            return new Equation(coeffs, Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
        }
        m = BETWEEN.matcher(line);
        if (m.matches()) {
            String name = m.group(1), p1 = m.group(2), p2 = m.group(3);
            register(name, varIndex); register(p1, varIndex); register(p2, varIndex);
            Map<String, Integer> coeffs = new LinkedHashMap<>();
            coeffs.put(name, 2);
            coeffs.merge(p1, -1, Integer::sum);
            coeffs.merge(p2, -1, Integer::sum);
            return new Equation(coeffs, 0, 0);
        }
        throw new IllegalArgumentException("Unparsable line: " + line);
    }

    static void register(String name, Map<String, Integer> varIndex) {
        varIndex.putIfAbsent(name, varIndex.size());
    }

    record Equation(Map<String, Integer> coeffs, int rhsX, int rhsY) {}

    /** Exact rational arithmetic so Gaussian elimination never loses precision. */
    static final class Fraction {
        static final Fraction ZERO = Fraction.of(0);
        final BigInteger num, den; // den always > 0, gcd(num,den) == 1

        private Fraction(BigInteger num, BigInteger den) {
            if (den.signum() == 0) throw new ArithmeticException("division by zero");
            if (den.signum() < 0) { num = num.negate(); den = den.negate(); }
            BigInteger g = num.gcd(den);
            if (g.signum() != 0) { num = num.divide(g); den = den.divide(g); }
            this.num = num; this.den = den;
        }

        static Fraction of(long n) { return new Fraction(BigInteger.valueOf(n), BigInteger.ONE); }

        boolean isZero() { return num.signum() == 0; }

        Fraction add(Fraction o) { return new Fraction(num.multiply(o.den).add(o.num.multiply(den)), den.multiply(o.den)); }
        Fraction sub(Fraction o) { return new Fraction(num.multiply(o.den).subtract(o.num.multiply(den)), den.multiply(o.den)); }
        Fraction mul(Fraction o) { return new Fraction(num.multiply(o.num), den.multiply(o.den)); }
        Fraction div(Fraction o) { return new Fraction(num.multiply(o.den), den.multiply(o.num)); }

        @Override
        public String toString() {
            if (den.equals(BigInteger.ONE)) return num.toString();
            return num + "/" + den; // shouldn't happen for a fully-determined integer answer
        }
    }
}