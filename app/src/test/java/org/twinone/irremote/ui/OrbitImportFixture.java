package org.twinone.irremote.ui;
import org.twinone.irremote.components.Button;
import org.twinone.irremote.components.Remote;
import org.twinone.irremote.components.NavigationAction;
/** Representative customized import with circular and icon-prefixed controls. */
public final class OrbitImportFixture {
    public static Remote remote() {
        Remote r=new Remote(); r.name="LG TV · Titan Orbit"; r.details.w=1080; r.details.h=1600; r.details.organize=false;
        String[] labels={"↑ UP","↓ DOWN","← LEFT","→ RIGHT","✓ OK","↩ BACK","⌂ HOME","⚙️ SETTINGS","⇥ INPUT",
                "🔊 VOL +","🔉 VOL −","⏪ REWIND","▶ PLAY","⏸ PAUSE","⏩ FAST-FORWARD","⏻ POWER","MUTE"};
        for (NavigationAction a:NavigationAction.values()) {
            int i=a.preferenceIndex; Button b=button(100+i,labels[i],150+(i%3)*270,240+(i/3)*200);
            if(i==6){b.x=140;b.y=300;} if(i==7){b.x=680;b.y=300;}
            if(i==9){b.x=930;b.y=440;} if(i==10){b.x=930;b.y=650;} r.buttons.add(b);
        }
        r.buttons.add(button(999,"🏠 HOME",280,480)); r.buttons.add(button(1000,"▲ UP",350,500));
        r.buttons.add(button(1001,"▶ PLAY",420,520)); r.buttons.add(button(501,"⏻ POWER",100,20));
        r.buttons.add(button(502,"Plex",400,20));
        return Remote.deserialize(r.serialize());
    }
    private static Button button(int uid,String text,float x,float y) {
        Button b=new Button(0,text); b.uid=uid; b.x=x; b.y=y; b.w=b.h=144;
        b.setCornerRadius(1000); b.bg=Button.BG_BLUE; b.fg=23;
        b.code=String.format(java.util.Locale.ROOT,"0000 006d 0001 0000 0015 %04x",256+uid); return b;
    }
}
