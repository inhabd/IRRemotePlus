/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.ir;

import java.util.Arrays;

/** Durations here are microseconds, unlike legacy Signal's carrier-cycle units. */
public final class TransmissionPlan {
    public final int frequency;
    public final int[] first, repeat;
    public final long firstPeriodUs, repeatPeriodUs;
    public final String protocol;

    private TransmissionPlan(int frequency, int[] first, int[] repeat,
                             long firstPeriodUs, long repeatPeriodUs, String protocol) {
        this.frequency = frequency;
        this.first = payload(first);
        this.repeat = payload(repeat);
        this.firstPeriodUs = firstPeriodUs;
        this.repeatPeriodUs = repeatPeriodUs;
        this.protocol = protocol;
        validate(this.first);
        if (this.repeat.length > 0) validate(this.repeat);
    }

    public static TransmissionPlan fromMicroseconds(Signal signal) {
        int[] p = signal.getPattern();
        int split = signal.getIntroLength();
        // Infer NEC only for one validated 32-bit data frame, optionally followed
        // by one short repeat as found in upstream LG database entries.
        if ((p.length == 68 || p.length == 72) && necData(p)
                && (p.length == 68 || necRepeat(Arrays.copyOfRange(p, 68, 72)))
                && (split == p.length || split == 68)
                && signal.getFrequency() >= 36000 && signal.getFrequency() <= 40000) {
            return new TransmissionPlan(signal.getFrequency(), Arrays.copyOf(p, 68),
                    new int[]{9000, 2250, 560, 96190}, 108000, 108000, "NEC32 / 108 ms");
        }
        int[] intro = Arrays.copyOfRange(p, 0, split);
        int[] repeat = Arrays.copyOfRange(p, split, p.length);
        if (intro.length == 0) intro = repeat; // repeat-only Pronto starts immediately
        return new TransmissionPlan(signal.getFrequency(), intro, repeat, sum(intro),
                sum(repeat), repeat.length == 0 ? "one-shot (no known repeat)" : "Pronto intro/repeat");
    }

    private static boolean near(int value, int expected) {
        return Math.abs(value - expected) <= expected * 0.22;
    }

    private static boolean necRepeat(int[] p) {
        return p.length == 4 && near(p[0], 9000) && near(p[1], 2250)
                && near(p[2], 560) && p[3] >= 10000;
    }

    private static boolean necData(int[] p) {
        if (!near(p[0], 9000) || !near(p[1], 4500) || !near(p[66], 560) || p[67] < 10000)
            return false;
        int bits = 0;
        for (int i = 0; i < 32; i++) {
            if (!near(p[2 + i * 2], 560)) return false;
            int space = p[3 + i * 2];
            if (near(space, 1690)) bits |= 1 << i;
            else if (!near(space, 560)) return false;
        }
        return (((bits >>> 16) ^ (bits >>> 24)) & 255) == 255;
    }

    public static long sum(int[] p) {
        long total = 0;
        for (int value : p) total += value;
        return total;
    }

    private static int[] payload(int[] p) {
        // Schedule the trailing silence outside the blocking Android HAL call.
        return Arrays.copyOf(p, p.length > 0 && p.length % 2 == 0 ? p.length - 1 : p.length);
    }

    private static void validate(int[] p) {
        if (p.length == 0 || sum(p) >= 2000000)
            throw new IllegalArgumentException("IR payload must be nonempty and shorter than 2 seconds");
        for (int value : p) if (value <= 0) throw new IllegalArgumentException("IR duration must be positive");
    }
}
