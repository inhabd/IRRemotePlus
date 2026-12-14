/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.ui;

import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.*;
import android.content.ClipData;
import android.content.ClipboardManager;
import androidx.appcompat.app.AlertDialog;
import org.twinone.androidlib.compat.ToolbarActivity;
import org.twinone.irremote.R;
import org.twinone.irremote.components.PlusShortcuts;
import org.twinone.irremote.components.PlusKeyboard;
import org.twinone.irremote.components.Remote;
import org.twinone.irremote.ir.io.Transmitter;
import org.twinone.irremote.ir.io.IrDiagnostics;
import java.util.ArrayList;

/** Optional controls live outside the user's imported remote layout. */
public class PlusActivity extends ToolbarActivity {
    private String remote;
    private LinearLayout content;
    private boolean capture;
    private PlusKeyboard keyboard;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_empty);
        setTitle("IR Remote Plus");
        remote = getIntent().getStringExtra("remote");
        keyboard = new PlusKeyboard(this);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        content.setPadding(pad, pad, pad, pad); scroll.addView(content);
        ((android.view.ViewGroup) findViewById(R.id.container)).addView(scroll);
        text("Target: Unihertz Titan 2 Elite / Android 17 / LG OLED55BXPUA. Hardware compatibility is UNTESTED.\n"
                + "Quick Access sends a timed number-key hold. First register apps in the TV's Quick Access menu using its remote. "
                + "Defaults: Plex 1, Netflix 2, Disney+ 3, YouTube 4. These are TV assignments, not direct app-launch codes.\n"
                + "Selected remote: " + (remote == null ? "none; using upstream LG digits" : remote)
                + ". Missing digits use the unverified upstream LG profile.\nReleasing a touch/key stops future frames. A blocking HAL frame cannot be aborted.");
        for (int i = 0; i < 4; i++) {
            final int slot = i;
            button(PlusShortcuts.NAMES[i], () -> attempt(() -> PlusShortcuts.run(this, remote, slot)));
            button("Configure " + PlusShortcuts.NAMES[i] + " digit and duration", () -> configure(slot));
        }
        button("STOP transmission", this::stop);
        button("Joystick button mapping", this::joystickMapping);
        button("Bind a physical key", this::captureKey);
        button("Clear keyboard bindings for this remote", () -> {
            android.content.SharedPreferences p = PlusShortcuts.prefs(this);
            android.content.SharedPreferences.Editor e = p.edit();
            for (String key : p.getAll().keySet()) if (key.startsWith(PlusKeyboard.prefix(remote))) e.remove(key);
            e.apply(); toast("Bindings cleared");
        });
        button("Short NEC burst tests (digit 1)", this::burstTests);
        button("View / copy diagnostics", this::diagnostics);
    }
    private void text(String value) { TextView t = new TextView(this); t.setText(value); content.addView(t); }
    private void button(String label, Runnable run) {
        android.widget.Button b = new android.widget.Button(this); b.setText(label);
        b.setOnClickListener(v -> run.run()); content.addView(b);
    }
    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }
    private void attempt(Runnable action) {
        try { action.run(); } catch (RuntimeException e) { IrDiagnostics.record("ERROR " + e.getMessage()); toast(e.getMessage()); }
    }
    private void stop() { Transmitter t = Transmitter.getInstance(this); if (t != null) t.pause(); }
    private void configure(int slot) {
        stop();
        LinearLayout form = new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        EditText digit = new EditText(this); digit.setHint("TV number (1–8)"); digit.setInputType(2);
        digit.setText(String.valueOf(PlusShortcuts.prefs(this).getInt("digit_" + slot, slot + 1)));
        EditText duration = new EditText(this); duration.setHint("Hold duration ms (200–5000)"); duration.setInputType(2);
        duration.setText(String.valueOf(PlusShortcuts.prefs(this).getInt("duration_" + slot, 1500)));
        form.addView(digit); form.addView(duration);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(PlusShortcuts.NAMES[slot])
                .setView(form).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(-1).setOnClickListener(v -> {
            try {
                int d = Integer.parseInt(digit.getText().toString()), ms = Integer.parseInt(duration.getText().toString());
                if (d < 1 || d > 8 || ms < 200 || ms > 5000) throw new IllegalArgumentException();
                PlusShortcuts.prefs(this).edit().putInt("digit_" + slot, d).putInt("duration_" + slot, ms).apply();
                dialog.dismiss();
            } catch (RuntimeException e) { toast("Use a number 1–8 and duration 200–5000 ms"); }
        })); dialog.show();
    }
    private void captureKey() { stop(); capture = true; toast("Press the physical key to bind; Back cancels"); }
    private void joystickMapping() {
        stop();
        if (remote==null) { toast("Select an imported remote first"); return; }
        new AlertDialog.Builder(this).setTitle("Map navigation action")
                .setItems(org.twinone.irremote.components.JoystickBindings.NAMES,(dialog,direction)->{
                    Remote selected=Remote.load(this,remote);
                    ArrayList<String> labels=new ArrayList<>(); labels.add("Automatic (semantic key, label or icon ID)");
                    for (org.twinone.irremote.components.Button b:selected.buttons)
                        labels.add("Button uid " + b.uid + ": " + (b.text==null ? "ID " + b.id : b.text));
                    new AlertDialog.Builder(this).setTitle(org.twinone.irremote.components.JoystickBindings.NAMES[direction])
                            .setItems(labels.toArray(new String[0]),(d,which)->{
                                org.twinone.irremote.components.JoystickBindings.bind(this,remote,direction,
                                        which==0 ? 0 : selected.buttons.get(which-1).uid);
                                toast("Joystick mapping saved");
                            }).setNegativeButton("Cancel",null).show();
                }).setNegativeButton("Cancel",null).show();
    }
    private void chooseTarget(int code) {
        ArrayList<String> labels = new ArrayList<>(); ArrayList<Integer> targets = new ArrayList<>();
        labels.add("Unbind"); targets.add(0);
        for (int i = 0; i < 4; i++) { labels.add("Quick Access: " + PlusShortcuts.NAMES[i]); targets.add(-i - 1); }
        if (remote != null) for (org.twinone.irremote.components.Button b : Remote.load(this, remote).buttons) {
            labels.add("Button uid " + b.uid + ": " + (b.text == null ? "ID " + b.id : b.text)); targets.add(b.uid);
        }
        new AlertDialog.Builder(this).setTitle(KeyEvent.keyCodeToString(code))
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    PlusShortcuts.prefs(this).edit().putInt(PlusKeyboard.prefix(remote) + code, targets.get(which)).apply();
                    toast("Saved " + KeyEvent.keyCodeToString(code) + " → " + labels.get(which));
                }).setNegativeButton("Cancel", null).show();
    }
    private void burstTests() {
        stop();
        final int[] ms = {100, 324, 540, 1000, 1870};
        new AlertDialog.Builder(this).setTitle("Upstream LG digit 1: short NEC frame test")
                .setItems(new String[]{"100 ms (intro only)", "324 ms", "540 ms", "1000 ms", "1870 ms (short calls)"},
                        (d, which) -> attempt(() -> {
                            Transmitter t = Transmitter.getInstance(this);
                            if (t == null) throw new IllegalStateException("No IR emitter");
                            IrDiagnostics.record("TEST requestedDurationMs=" + ms[which]);
                            t.transmitFor(PlusShortcuts.digit(this, null, 1), ms[which]);
                        })).setNegativeButton("Cancel", null).show();
    }
    private void diagnostics() {
        stop();
        new AlertDialog.Builder(this).setTitle("IR diagnostics").setMessage(IrDiagnostics.report())
                .setPositiveButton("Copy", (d, w) -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                        .setPrimaryClip(ClipData.newPlainText("IR Remote Plus", IrDiagnostics.report())))
                .setNegativeButton("Close", null).show();
    }
    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        if (capture) {
            if (event.getAction() == KeyEvent.ACTION_UP) {
                capture = false;
                if (event.getKeyCode() != KeyEvent.KEYCODE_BACK) chooseTarget(event.getKeyCode());
            }
            return true;
        }
        if (keyboard != null && hasWindowFocus() && !(getCurrentFocus() instanceof EditText)
                && keyboard.dispatch(event, remote)) return true;
        return super.dispatchKeyEvent(event);
    }
    @Override protected void onPause() { capture = false; stop(); if (keyboard != null) keyboard.cancel(); super.onPause(); }
    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) { stop(); if (keyboard != null) keyboard.cancel(); }
    }
}
