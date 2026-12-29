package io.github.nokibanl.amberconsole;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Random;

public class SumTest {
    private static void solves(String sum, String answer) {
        BigDecimal result = Sum.solve(sum);
        assertEquals(sum, 0, new BigDecimal(answer).compareTo(result));
    }

    @Test
    public void solvesSums() {
        solves("0.1+0.2", "0.3");
        solves("2+3*4", "14");
        solves("10-4-3", "3");
        solves("-5*-2", "10");
        solves("1/8", "0.125");
        solves("200+10%", "220");
        solves("200*10%", "20");
        solves("50%", "0.5");
    }

    @Test
    public void refusesWhatCannotBeSolved() {
        for (String sum : new String[] {"", "1/0", "5+", "-", "1..2"}) assertNull(sum, Sum.solve(sum));
    }

    @Test
    public void anyRowOfKeysIsSafe() {
        Random random = new Random(1);
        for (int i = 0; i < 20_000; i++) {
            String sum = "";
            for (int key = 0; key < 30; key++) sum = Sum.press(sum, "0123456789.+-*/%".charAt(random.nextInt(16)));
            Sum.solve(sum);
        }
    }
}
