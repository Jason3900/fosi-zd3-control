package io.jason.zd3remote;

enum Key {
    POWER("电源", 0x05),
    MUTE("静音", 0x02),
    UP("音量 +", 0x03),
    DOWN("音量 −", 0x07),
    PLAY("播放 / 暂停", 0x0A),
    NEXT("下一曲", 0x06),
    PREVIOUS("上一曲", 0x04),
    COAX("同轴", 0x09),
    OPTICAL("光纤", 0x08),
    USB("USB", 0x11),
    HDMI("HDMI ARC", 0x13),
    BT("蓝牙", 0x15),
    DISPLAY("显示屏", 0x01);

    static final int CARRIER_HZ = 38000;
    final String label;
    private final int command;

    Key(String label, int command) {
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
