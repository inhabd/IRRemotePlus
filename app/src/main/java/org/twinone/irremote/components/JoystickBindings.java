/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.components;

import android.content.Context;
import java.util.Locale;

/** Preferences live outside the imported remote schema and are scoped to its name. */
public final class JoystickBindings {
    public static final String[] NAMES = {"Up", "Down", "Left", "Right", "OK", "Back", "Home", "Menu", "Input"};
    public static final int[] IDS = {Button.ID_NAV_UP, Button.ID_NAV_DOWN, Button.ID_NAV_LEFT, Button.ID_NAV_RIGHT, Button.ID_NAV_OK,
            Button.ID_BACK, Button.ID_HOME, Button.ID_MENU, Button.ID_SRC};
    private static final String[][] LABELS = {
            {"UP","NAV UP","DPAD UP","D PAD UP","↑","▲"},
            {"DOWN","NAV DOWN","DPAD DOWN","D PAD DOWN","↓","▼"},
            {"LEFT","NAV LEFT","DPAD LEFT","D PAD LEFT","←","◀"},
            {"RIGHT","NAV RIGHT","DPAD RIGHT","D PAD RIGHT","→","▶"},
            {"OK","ENTER","SELECT"}, {"BACK","RETURN"}, {"HOME","SMART","SMART HOME"},
            {"MENU","SETTINGS","SETTING","OPTIONS"}, {"INPUT","SOURCE","INPUT SELECT"}
    };
    public static final String[] MODES = {"Buttons only", "Joystick + buttons", "Joystick replaces navigation buttons"};
    private static String scope(String name) { return "joystick_" + name + "_"; }
    public static int mode(Context c, String name) { return PlusShortcuts.prefs(c).getInt(scope(name) + "mode", 0); }
    public static void mode(Context c, String name, int mode) { PlusShortcuts.prefs(c).edit().putInt(scope(name) + "mode", mode).apply(); }
    public static void bind(Context c, String name, int direction, int uid) {
        PlusShortcuts.prefs(c).edit().putInt(scope(name) + direction, uid).apply();
    }
    public static Button[] resolve(Context c, Remote remote) {
        return java.util.Arrays.copyOf(resolveActions(c,remote),5);
    }
    public static Button[] resolveActions(Context c, Remote remote) {
        Button[] result = new Button[NAMES.length];
        for (int i = 0; i < result.length; i++) {
            int uid = PlusShortcuts.prefs(c).getInt(scope(remote.name) + i, 0);
            if (uid != 0) { result[i] = remote.getButton(uid); continue; }
            // Visible labels describe custom imported layouts more reliably than
            // inherited numeric IDs, which may refer to unrelated commands.
            result[i] = findLabel(remote,i);
            if (result[i] != null) continue;
            Button fallback=remote.getButtonById(IDS[i]);
            // Only icon/unlabelled controls can safely fall back to semantic IDs.
            // A labelled POWER, app shortcut or volume key must never become Up/Menu.
            if (fallback!=null && normalize(fallback.text).isEmpty()) result[i]=fallback;
        }
        return result;
    }
    private static String normalize(String text) {
        return text==null ? "" : text.trim().toUpperCase(Locale.ROOT).replace('_',' ').replace('-',' ').replaceAll("\\s+"," ");
    }
    private static Button findLabel(Remote remote,int action) {
        for (String alias:LABELS[action]) for (Button b:remote.buttons)
            if (alias.equals(normalize(b.text))) return b;
        return null;
    }
}
