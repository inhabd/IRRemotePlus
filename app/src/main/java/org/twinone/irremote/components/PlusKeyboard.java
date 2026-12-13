/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.components;

import android.content.Context;
import android.view.KeyEvent;
import org.twinone.irremote.ir.io.Transmitter;
import org.twinone.irremote.ir.io.IrDiagnostics;

/** Bindings are scoped to a remote; OS key auto-repeat never starts another command. */
public final class PlusKeyboard {
    private final Context context;
    private int active = -1;
    private final java.util.HashSet<Integer> consumed = new java.util.HashSet<>();
    public PlusKeyboard(Context c) { context = c; }
    public static String prefix(String remote) { return "key_" + String.valueOf(remote) + "_"; }
    public boolean dispatch(KeyEvent event, String remoteName) {
        int key = event.getKeyCode();
        if (event.getAction() == KeyEvent.ACTION_UP) {
            boolean handled = consumed.remove(key);
            if (active == key) cancel();
            return handled;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
        int target = PlusShortcuts.prefs(context).getInt(prefix(remoteName) + key, 0);
        if (target == 0) return false;
        consumed.add(key);
        if (event.getRepeatCount() != 0) return true;
        cancel(); active = key;
        try {
            if (target < 0) {
                PlusShortcuts.run(context, remoteName, -target - 1);
                active = -1; // A shortcut is a timed macro, as with its on-screen button.
            }
            else if (remoteName != null) {
                Button button = Remote.load(context, remoteName).getButton(target);
                Transmitter t = Transmitter.getInstance(context);
                if (button != null && t != null) t.startTransmitting(button.getSignal());
                else throw new IllegalArgumentException("Binding target no longer exists");
            }
        } catch (RuntimeException e) { IrDiagnostics.record("ERROR keyboard: " + e.getMessage()); cancel(); }
        return true;
    }
    public void cancel() {
        Transmitter t = Transmitter.getInstance(context);
        if (t != null) t.pause();
        active = -1;
    }
}
