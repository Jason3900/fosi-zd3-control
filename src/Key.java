package io.jason.zd3remote;

enum Key {
    POWER(R.string.power, 0x05),
    MUTE(R.string.mute, 0x02),
    UP(R.string.up, 0x03),
    DOWN(R.string.down, 0x07),
    PLAY(R.string.play, 0x0A),
    NEXT(R.string.next, 0x06),
    PREVIOUS(R.string.previous, 0x04),
    COAX(R.string.coax, 0x09),
    OPTICAL(R.string.optical, 0x08),
    USB(R.string.usb, 0x11),
    HDMI(R.string.hdmi, 0x13),
    BT(R.string.bt, 0x15),
    DISPLAY(R.string.display, 0x01);

    static final int CARRIER_HZ = 38000;
    final int label;
    private final int command;

    Key(int label, int command) {
        this.label = label;
        this.command = command;
    }

    // NECext: preserve both address bytes. Send every byte least significant bit first.
    int[] pattern() {
        int[] timings = new int[67];
        timings[0] = 9000;
        timings[1] = 4500;
        int index = 2;
        for (int value : new int[]{0xFA, 0x01, command, command ^ 0xFF}) {
            for (int bit = 0; bit < 8; bit++) {
                timings[index++] = 560;
                timings[index++] = (value & (1 << bit)) == 0 ? 560 : 1690;
            }
        }
        timings[index] = 560;
        return timings;
    }
}
