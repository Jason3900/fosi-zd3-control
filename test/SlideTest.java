package io.jason.zd3remote;

public final class SlideTest {
    private static final SlideSteps slider = new SlideSteps();

    private static void check(float y, long time, Key expected) {
        Key key = slider.move(y, 15, time);
        if (key != expected) throw new AssertionError(time + " expected " + expected + " got " + key);
    }

    public static void main(String[] args) {
        slider.begin(120);
        check(120, 0, null);
        check(115, 10, null);
        check(105, 50, Key.UP);
        check(80, 80, null);
        check(65, 190, Key.UP);
        check(65, 350, null);
        check(81, 360, Key.DOWN);
        check(114, 520, Key.DOWN);
        slider.end();
        check(160, 800, null);
        slider.begin(160);
        check(160, 860, null);
        check(130, 880, Key.UP);
        check(100, 920, null);
        check(125, 1030, Key.DOWN);
        slider.end();
        // A fast movement followed by a stationary finger and release must not add a step.
        slider.begin(130);
        check(110, 1200, Key.UP);
        check(80, 1250, null);
        check(80, 1800, null);
        slider.end();
        // An immediate second gesture has its own rate limit.
        slider.begin(80);
        check(60, 1900, Key.UP);
        slider.end();
        slider.begin(60);
        check(80, 1990, Key.DOWN);
        slider.end();
        System.out.println("Volume slide: tap, jitter, up, down, throttle, reversal and release passed");
    }
}
