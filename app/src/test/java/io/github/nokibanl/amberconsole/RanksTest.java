package io.github.nokibanl.amberconsole;

import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Random;

public class RanksTest {
    @Test
    public void neverTheSameRankTwiceAndEveryRankComesUp() {
        Random random = new Random(1);
        int[] seen = new int[Ranks.OTHERS.length];
        int last = -1;
        for (int i = 0; i < 8000; i++) {
            int next = Ranks.choose(last, random);
            assertNotEquals(last, next);
            seen[next]++;
            last = next;
        }
        for (int count : seen) assertTrue(count > 700);
    }
}
