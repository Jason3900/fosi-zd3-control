package io.jason.zd3remote;

/** Maps relative movement to individual volume steps without a backlog of unsent steps. */
final class SlideSteps {
    private static final int INTERVAL_MS = 135;
    private float anchor;
    private float last;
    private int direction;
    private long next;
    private boolean active;

    void begin(float y) {
        last = anchor = y;
        direction = 0;
        next = 0;
        active = true;
    }

    Key move(float y, float threshold, long time) {
        if (!active || y == last) return null;
        if ((y - last) * direction < 0) {
            anchor = last;
            direction = 0;
        }
        last = y;
        float distance = y - anchor;
        if (Math.abs(distance) < threshold) return null;
        direction = distance < 0 ? -1 : 1;
        if (time < next) return null;
        anchor = y;
        next = time + INTERVAL_MS;
        return direction < 0 ? Key.UP : Key.DOWN;
    }

    void end() {
        active = false;
    }
}
