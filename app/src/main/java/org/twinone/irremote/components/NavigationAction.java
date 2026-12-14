/* GPL-3.0-or-later. Command keys never depend on labels, icons or visual order. */
package org.twinone.irremote.components;

import org.twinone.irremote.R;
import java.util.Locale;

public enum NavigationAction {
    UP(0,"up","Up",Button.ID_NAV_UP,R.drawable.orbit_up,false,"UP","NAV UP","DPAD UP","D PAD UP"),
    DOWN(1,"down","Down",Button.ID_NAV_DOWN,R.drawable.orbit_down,false,"DOWN","NAV DOWN","DPAD DOWN","D PAD DOWN"),
    LEFT(2,"left","Left",Button.ID_NAV_LEFT,R.drawable.orbit_left,false,"LEFT","NAV LEFT","DPAD LEFT","D PAD LEFT"),
    RIGHT(3,"right","Right",Button.ID_NAV_RIGHT,R.drawable.orbit_right,false,"RIGHT","NAV RIGHT","DPAD RIGHT","D PAD RIGHT"),
    OK(4,"ok","OK",Button.ID_NAV_OK,R.drawable.orbit_ok,false,"OK","ENTER","SELECT"),
    BACK(5,"back","Back",Button.ID_BACK,R.drawable.orbit_back,false,"BACK","RETURN"),
    HOME(6,"home","Home",Button.ID_HOME,R.drawable.orbit_home,false,"HOME","SMART","SMART HOME"),
    MENU(7,"menu","Settings",Button.ID_MENU,R.drawable.orbit_settings,false,"MENU","SETTINGS","SETTING","OPTIONS"),
    INPUT(8,"input","Input",Button.ID_SRC,R.drawable.orbit_input,false,"INPUT","SOURCE","INPUT SELECT"),
    VOLUME_UP(9,"volume_up","Vol +",Button.ID_VOL_UP,R.drawable.orbit_volume_up,true,"VOL+","VOL +","VOLUME+","VOLUME +","VOLUME UP","VOL UP"),
    VOLUME_DOWN(10,"volume_down","Vol -",Button.ID_VOL_DOWN,R.drawable.orbit_volume_down,true,"VOL-","VOL -","VOLUME-","VOLUME -","VOLUME DOWN","VOL DOWN"),
    REWIND(11,"rewind","Rewind",Button.ID_RWD,R.drawable.orbit_rewind,true,"REWIND","REW","RWD","RW"),
    PLAY(12,"play","Play",Button.ID_PLAY,R.drawable.orbit_play,false,"PLAY"),
    PAUSE(13,"pause","Pause",Button.ID_PAUSE,R.drawable.orbit_pause,false,"PAUSE"),
    FAST_FORWARD(14,"fast_forward","Forward",Button.ID_FFWD,R.drawable.orbit_fast_forward,true,"FAST FORWARD","FORWARD","FFWD","FF","FWD"),
    POWER(15,"power","Power",Button.ID_POWER,R.drawable.orbit_power,false,"POWER","POWER TOGGLE"),
    MUTE(16,"mute","Mute",Button.ID_MUTE,R.drawable.orbit_mute,false,"MUTE");

    // Mapping preference indices 0..8 are unchanged from 1.9.x.
    public final int preferenceIndex, buttonId, icon;
    public final String key, label;
    public final boolean repeatable;
    public final String[] aliases;
    NavigationAction(int index,String key,String label,int id,int icon,boolean repeatable,String... aliases) {
        this.preferenceIndex=index; this.key=key; this.label=label; this.buttonId=id;
        this.icon=icon; this.repeatable=repeatable; this.aliases=aliases;
    }
    public static NavigationAction fromPreferenceIndex(int index) {
        for (NavigationAction action:values()) if (action.preferenceIndex==index) return action;
        throw new IllegalArgumentException("Unknown navigation action index: "+index);
    }
    public static NavigationAction fromKey(String key) {
        if (key==null) return null;
        String value=key.toLowerCase(Locale.ROOT).trim().replace('-','_').replace(' ','_');
        if (value.startsWith("nav_")) value=value.substring(4);
        if (value.equals("settings")) return MENU;
        if (value.equals("select") || value.equals("enter")) return OK;
        for (NavigationAction action:values()) if (action.key.equals(value)) return action;
        return null;
    }
}
