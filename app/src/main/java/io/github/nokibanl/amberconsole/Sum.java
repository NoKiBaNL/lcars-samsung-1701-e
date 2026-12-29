package io.github.nokibanl.amberconsole;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * The arithmetic of the calculator. It works with decimal numbers, so 0.1 + 0.2 is exactly 0.3.
 * A sum is a text such as "12+3*4". Multiplying and dividing go first.
 */
final class Sum {
    private static final MathContext PRECISION = new MathContext(16, RoundingMode.HALF_EVEN);
    /** Longer sums do not fit on the screen. */
    static final int MOST = 60;

    private final String text;
    private int at;
    /** Whether the last value ended with a percent sign. */
    private boolean percent;

    private Sum(String text) {
        this.text = text;
    }

    /** The answer, or null when the sum is not finished or impossible, such as dividing by zero. */
    static BigDecimal solve(String text) {
        try {
            Sum sum = new Sum(text);
            BigDecimal answer = sum.total();
            return sum.at == text.length() ? answer : null;
        } catch (ArithmeticException | NumberFormatException e) {
            return null;
        }
    }

    /** Adds one key to a sum, and leaves the sum alone when the key does not fit there. */
    static String press(String sum, char key) {
        if (sum.length() >= MOST) return sum;
        char last = sum.isEmpty() ? ' ' : sum.charAt(sum.length() - 1);
        if (Character.isDigit(key)) return last == '%' ? sum : sum + key;
        if (key == '.') {
            int from = sum.length();
            while (from > 0 && Character.isDigit(sum.charAt(from - 1))) from--;
            // A number has one point at most
            if (last == '.' || last == '%' || from > 0 && sum.charAt(from - 1) == '.') return sum;
            return from == sum.length() ? sum + "0." : sum + ".";
        }
        if (key == '%') return Character.isDigit(last) ? sum + '%' : sum;
        if (sum.isEmpty() || sum.equals("-")) return key == '-' ? "-" : "";
        // A new sign replaces the old one, but "5*-" is the start of a negative number
        if (key == '-' && (last == '*' || last == '/')) return sum + key;
        int end = sum.length();
        while (end > 0 && "+-*/.".indexOf(sum.charAt(end - 1)) >= 0) end--;
        return end == 0 ? sum : sum.substring(0, end) + key;
    }

    private BigDecimal total() {
        BigDecimal left = product();
        while (at < text.length() && (text.charAt(at) == '+' || text.charAt(at) == '-')) {
            boolean plus = text.charAt(at++) == '+';
            BigDecimal right = product();
            // As on other calculators, 200 + 10% is 220
            if (percent) right = left.multiply(right, PRECISION);
            left = plus ? left.add(right, PRECISION) : left.subtract(right, PRECISION);
        }
        return left;
    }

    private BigDecimal product() {
        BigDecimal left = value();
        boolean single = percent;
        while (at < text.length() && (text.charAt(at) == '*' || text.charAt(at) == '/')) {
            boolean times = text.charAt(at++) == '*';
            BigDecimal right = value();
            left = times ? left.multiply(right, PRECISION) : left.divide(right, PRECISION);
            single = false;
        }
        percent = single;
        return left;
    }

    private BigDecimal value() {
        int from = at;
        if (at < text.length() && text.charAt(at) == '-') at++;
        while (at < text.length() && (Character.isDigit(text.charAt(at)) || text.charAt(at) == '.')) at++;
        BigDecimal value = new BigDecimal(text.substring(from, at));
        percent = at < text.length() && text.charAt(at) == '%';
        if (!percent) return value;
        at++;
        return value.movePointLeft(2);
    }
}
