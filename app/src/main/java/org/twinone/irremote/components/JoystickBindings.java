/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.components;

import android.content.Context;
import java.util.Locale;

/** Preferences live outside the imported remote schema and are scoped to its name. */
public final class JoystickBindings {
    public static final String[] NAMES = {"Up", "Down", "Left", "Right", "OK"};
    public static final int[] IDS = {Button.ID_NAV_UP, Button.ID_NAV_DOWN, Button.ID_NAV_LEFT, Button.ID_NAV_RIGHT, Button.ID_NAV_OK};
    public static final String[] MODES = {"Buttons only", "Joystick + buttons", "Joystick replaces navigation buttons"};
    private static String scope(String name) { return "joystick_" + name + "_"; }
    public static int mode(Context c, String name) { return PlusShortcuts.prefs(c).getInt(scope(name) + "mode", 0); }
    public static void mode(Context c, String name, int mode) { PlusShortcuts.prefs(c).edit().putInt(scope(name) + "mode", mode).apply(); }
    public static void bind(Context c, String name, int direction, int uid) {
        PlusShortcuts.prefs(c).edit().putInt(scope(name) + direction, uid).apply();
    }
    public static Button[] resolve(Context c, Remote remote) {
        Button[] result = new Button[5];
        for (int i = 0; i < 5; i++) {
            int uid = PlusShortcuts.prefs(c).getInt(scope(remote.name) + i, 0);
            if (uid != 0) { result[i] = remote.getButton(uid); continue; }
            result[i] = remote.getButtonById(IDS[i]);
            if (result[i] != null) continue;
            for (Button b : remote.buttons) {
                String label = b.text == null ? "" : b.text.trim().toUpperCase(Locale.ROOT);
                boolean match = label.equals(NAMES[i].toUpperCase(Locale.ROOT));
                if (i == 0) match |= label.equals("↑") || label.equals("▲");
                if (i == 1) match |= label.equals("↓") || label.equals("▼");
                if (i == 2) match |= label.equals("←") || label.equals("◀");
                if (i == 3) match |= label.equals("→") || label.equals("▶");
                if (i == 4) match |= label.equals("ENTER") || label.equals("SELECT");
                if (match) { result[i] = b; break; }
            }
        }
        return result;
    }
}
