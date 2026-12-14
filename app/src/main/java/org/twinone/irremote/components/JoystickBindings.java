/* GPL-3.0-or-later. Preferences stay scoped to the original remote name. */
package org.twinone.irremote.components;

import android.content.Context;
import java.util.Locale;
import java.text.Normalizer;

public final class JoystickBindings {
    public static final String[] NAMES;
    public static final int[] IDS;
    public static final String[] MODES={"Buttons only","Titan Orbit + buttons","Titan Orbit replaces navigation"};
    static {
        NavigationAction[] actions=NavigationAction.values();
        NAMES=new String[actions.length]; IDS=new int[actions.length];
        for (NavigationAction action:actions) {
            NAMES[action.preferenceIndex]=action.label; IDS[action.preferenceIndex]=action.buttonId;
        }
    }
    private static String scope(String name) { return "joystick_"+name+"_"; }
    public static int mode(Context c,String name) { return PlusShortcuts.prefs(c).getInt(scope(name)+"mode",0); }
    public static void mode(Context c,String name,int mode) { PlusShortcuts.prefs(c).edit().putInt(scope(name)+"mode",mode).apply(); }
    public static void bind(Context c,String name,int action,int uid) { PlusShortcuts.prefs(c).edit().putInt(scope(name)+action,uid).apply(); }
    public static Button[] resolve(Context c,Remote remote) { return java.util.Arrays.copyOf(resolveActions(c,remote),5); }
    public static Button[] resolveActions(Context c,Remote remote) {
        Button[] result=new Button[NavigationAction.values().length];
        for (NavigationAction action:NavigationAction.values()) {
            int index=action.preferenceIndex;
            int uid=PlusShortcuts.prefs(c).getInt(scope(remote.name)+index,0);
            if (uid!=0) { result[index]=remote.getButton(uid); continue; }
            for (Button button:remote.buttons)
                if (NavigationAction.fromKey(button.action)==action) { result[index]=button; break; }
            if (result[index]!=null) continue;
            for (String alias:action.aliases) {
                for (Button button:remote.buttons) {
                    NavigationAction explicit=NavigationAction.fromKey(button.action);
                    if (explicit!=null && explicit!=action) continue;
                    if (alias.equals(normalize(button.text))) { result[index]=button; break; }
                }
                if (result[index]!=null) break;
            }
            if (result[index]!=null) continue;
            for (Button button:remote.buttons)
                if (decorativeOnly(normalize(button.text)) && semanticId(button)==action) { result[index]=button; break; }
        }
        return result;
    }
    /** Infer representation for duplicate removal independently of manual selection. */
    public static NavigationAction infer(Button button) {
        NavigationAction explicit=NavigationAction.fromKey(button.action);
        if (explicit!=null) return explicit;
        String label=normalize(button.text);
        if (decorativeOnly(label)) return semanticId(button);
        for (NavigationAction action:NavigationAction.values())
            for (String alias:action.aliases) if (label.equals(alias)) return action;
        return null;
    }
    private static NavigationAction semanticId(Button button) {
        NavigationAction explicit=NavigationAction.fromKey(button.action);
        if (explicit!=null) return explicit;
        for (NavigationAction action:NavigationAction.values()) if (action.buttonId==button.id) return action;
        if (button.id==Button.ID_SETTING) return NavigationAction.MENU;
        if (button.id==Button.ID_SMART) return NavigationAction.HOME;
        return null;
    }
    private static boolean decorativeOnly(String label) {
        return !label.matches(".*[\\p{L}\\p{N}].*");
    }
    private static String normalize(String text) {
        if (text==null) return "";
        String value=Normalizer.normalize(text,Normalizer.Form.NFKC).trim().toUpperCase(Locale.ROOT);
        if (value.equals("↑") || value.equals("▲")) return "UP";
        if (value.equals("↓") || value.equals("▼")) return "DOWN";
        if (value.equals("←")) return "LEFT";
        if (value.equals("→")) return "RIGHT";
        value=value.replace('\u2212','-').replace('\u2010','-').replace('\u2011','-')
                .replace('\u2012','-').replace('\u2013','-').replace('\u2014','-').replace('_',' ');
        value=value.replaceAll("(?<=\\p{L})-(?=\\p{L})"," ");
        // Strip decorative emoji/glyph prefixes, variation selectors and punctuation.
        // Ambiguous icon-only triangles use semantic IDs or explicit/manual mapping.
        return value.replaceAll("[^\\p{L}\\p{N}+-]+"," ").trim().replaceAll("\\s+"," ");
    }
}
