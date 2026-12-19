package io.jason.zd3remote;

import java.util.*;

public final class KeyTest {
    public static void main(String[] args) {
        String[] expected = {
            "POWER 05FA", "MUTE 02FD", "UP 03FC", "DOWN 07F8", "PLAY 0AF5",
            "NEXT 06F9", "PREVIOUS 04FB", "COAX 09F6", "OPTICAL 08F7",
            "USB 11EE", "HDMI 13EC", "BT 15EA", "DISPLAY 01FE"
        };
        Set<String> frames = new HashSet<>();
        if (Key.CARRIER_HZ != 38000) throw new AssertionError("carrier");
        for (String entry : expected) {
            Key key = Key.valueOf(entry.split(" ")[0]);
            int[] wave = key.pattern();
            if (wave.length != 67 || wave[0] != 9000 || wave[1] != 4500 || wave[66] != 560)
                throw new AssertionError("framing " + key);
            byte[] data = new byte[4];
            for (int bit = 0; bit < 32; bit++) {
                int mark = wave[2 + 2 * bit];
                int space = wave[3 + 2 * bit];
                if (mark != 560 || (space != 560 && space != 1690))
                    throw new AssertionError("pulse " + key);
                if (space > 1000) data[bit / 8] |= 1 << (bit % 8);
            }
            String frame = String.format("%02X%02X%02X%02X", data[0], data[1], data[2], data[3]);
            if (!frame.equals("FA01" + entry.split(" ")[1]) || !frames.add(frame))
                throw new AssertionError(key + " " + frame);
            System.out.println(key + " " + frame + " " + Arrays.stream(wave).sum() + " us");
        }
        if (frames.size() != Key.values().length) throw new AssertionError("coverage");
    }
}
