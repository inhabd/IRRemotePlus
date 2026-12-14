package org.twinone.irremote.ui;
import android.app.Activity;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.twinone.irremote.components.*;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class OrbitVolumeLabelsTest {
    @Test public void iconOnlyVolumeIdsAndDecoratedUnicodeMinusKeepTheirCommands() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();Remote r=new Remote();r.name="Volume styles";
        Button up=new Button(Button.ID_VOL_UP,"+");up.uid=1;up.code="38000,20,20";
        Button down=new Button(Button.ID_VOL_DOWN,"−");down.uid=2;down.code="38000,21,21";
        r.buttons.add(up);r.buttons.add(down);
        Button[] mapping=JoystickBindings.resolveActions(a,r);
        assertSame(up,mapping[9]);assertSame(down,mapping[10]);
        down.text="🔉 VOL –";assertSame(down,JoystickBindings.resolveActions(a,r)[10]);
        assertEquals("38000,20,20",up.code);assertEquals("38000,21,21",down.code);
    }
}
