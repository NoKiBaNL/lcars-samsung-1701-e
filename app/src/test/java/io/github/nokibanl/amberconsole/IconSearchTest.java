package io.github.nokibanl.amberconsole;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class IconSearchTest {
    private static int found(String words) {
        List<IconList.Entry> icons = new ArrayList<>();
        for (String name : new String[] {"Google Maps", "WhatsApp", "WhatsApp 2", "NU.nl", "Disney+"}) icons.add(new IconList.Entry(name, 1, null, null));
        return IconList.search(icons, words).size();
    }

    @Test
    public void findsEveryWordInAnyOrder() {
        assertEquals(5, found("  "));
        assertEquals(1, found("maps goo"));
        assertEquals(2, found("WHATS"));
        assertEquals(1, found("2 whatsapp"));
        assertEquals(1, found("+"));
        assertEquals(1, found("nu."));
        assertEquals(0, found("zzz"));
    }
}
