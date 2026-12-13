/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.components;

import android.content.Context;
import android.content.SharedPreferences;
import org.twinone.irremote.ir.Signal;
import org.twinone.irremote.ir.SignalFactory;
import org.twinone.irremote.ir.io.Transmitter;
import org.twinone.irremote.ir.io.IrDiagnostics;
import java.io.InputStream;
import java.util.Scanner;

public final class PlusShortcuts {
    public static final String[] NAMES = {"Plex", "Netflix", "Disney+", "YouTube"};
    public static SharedPreferences prefs(Context c) { return c.getSharedPreferences("ir_remote_plus", 0); }
    public static Signal digit(Context c, String remoteName, int digit) {
        if (digit < 0 || digit > 9) throw new IllegalArgumentException("Digit must be 0..9");
        int id = Button.ID_DIGIT_0 + digit;
        if (remoteName != null) {
            Button button = Remote.load(c, remoteName).getButtonById(id);
            if (button != null) {
                IrDiagnostics.record("Quick Access source=selected remote digit=" + digit);
                return button.getSignal();
            }
        }
        IrDiagnostics.record("Quick Access source=unverified upstream LG profile digit=" + digit);
        try (InputStream in = c.getAssets().open("db/TV/LG/b_" + id + ".button")) {
            return SignalFactory.parse(new Scanner(in, "UTF-8").useDelimiter("\\A").next());
        } catch (Exception e) { throw new IllegalArgumentException("LG digit unavailable", e); }
    }
    public static void run(Context c, String remoteName, int slot) {
        Transmitter t = Transmitter.getInstance(c);
        if (t == null) throw new IllegalStateException("No IR emitter");
        SharedPreferences p = prefs(c);
        int digit = p.getInt("digit_" + slot, slot + 1);
        long duration = p.getInt("duration_" + slot, 1500);
        IrDiagnostics.record("shortcut=" + NAMES[slot] + " digit=" + digit + " durationMs=" + duration);
        t.transmitFor(digit(c, remoteName, digit), duration);
    }
}
