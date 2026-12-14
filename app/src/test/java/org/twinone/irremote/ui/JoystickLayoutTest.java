package org.twinone.irremote.ui;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.twinone.irremote.R;
import org.twinone.irremote.components.Button;
import org.twinone.irremote.components.Remote;
import org.twinone.irremote.components.JoystickBindings;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class JoystickLayoutTest {
    static Remote remote() {
        Remote r=new Remote(); r.name="Test remote"; r.details.w=360; r.details.h=640; r.details.organize=false;
        int[] xs={120,120,20,220,120,120}, ys={120,320,220,220,220,0};
        String[] labels={"UP","DOWN","LEFT","RIGHT","OK","SLEEP"};
        for (int i=0;i<6;i++) {
            Button b=new Button(0,labels[i]); b.uid=i+1; b.x=xs[i]; b.y=ys[i]; b.w=b.h=80;
            b.code="0000 006d 0001 0000 0015 0100"; r.buttons.add(b);
        }
        return r;
    }
    static JoystickView pad(Activity a) {
        return new JoystickView(a,new boolean[]{true,true,true,true,true},false,new JoystickView.Listener(){
            public void start(int d){} public void stop(){} public void confirm(){}
        });
    }
    @Test public void replacementPreservesOriginalJsonAndOtherButtons() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=remote(); String json=r.serialize();
        Remote projection=JoystickLayout.remainder(a,r,JoystickBindings.resolveActions(a,r));
        assertEquals(1,projection.buttons.size()); assertEquals(6,projection.buttons.get(0).uid);
        assertEquals(r.getButton(6).code,projection.buttons.get(0).code); assertEquals(json,r.serialize());
    }
    @Test public void overlappingNonNavigationControlIsRetainedWithoutDuplicatingNavigation() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=remote();r.buttons.get(5).y=200;
        String json=r.serialize();Remote projection=JoystickLayout.remainder(a,r,JoystickBindings.resolveActions(a,r));
        assertEquals(1,projection.buttons.size());assertEquals(6,projection.buttons.get(0).uid);assertEquals(json,r.serialize());
    }
    @Test public void modesAndExplicitMappingsAreScopedToRemote() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=remote();
        assertEquals(0,JoystickBindings.mode(a,r.name));
        JoystickBindings.mode(a,r.name,2); assertEquals(2,JoystickBindings.mode(a,r.name));
        assertEquals(0,JoystickBindings.mode(a,"Other remote"));
        JoystickBindings.bind(a,r.name,0,6); assertEquals(6,JoystickBindings.resolve(a,r)[0].uid);
        JoystickBindings.bind(a,r.name,0,0); assertEquals(1,JoystickBindings.resolve(a,r)[0].uid);
    }
    @Test public void clearLabelsOverrideConflictingNumericIdsForEveryDirectionAndOk() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=new Remote(); r.name="Conflicting IDs";
        String[] labels={"DOWN","RIGHT","OK","UP","LEFT"};
        for (int i=0;i<5;i++) { Button b=new Button(JoystickBindings.IDS[i],labels[i]); b.uid=i+1; r.buttons.add(b); }
        Button[] mapping=JoystickBindings.resolve(a,r);
        for (int i=0;i<5;i++) assertEquals(JoystickBindings.NAMES[i].toUpperCase(java.util.Locale.ROOT),mapping[i].text);
    }
    @Test public void explicitManualMappingStillOverridesVisibleLabel() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=remote();
        JoystickBindings.bind(a,r.name,0,2); assertEquals("DOWN",JoystickBindings.resolve(a,r)[0].text);
    }
    @Test public void normalizedLabelsAndAuxiliaryActionsResolve() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=new Remote(); r.name="Auxiliary";
        String[] labels={"dpad_up","d-pad down","left","right","select","return","home","settings","source"};
        for (int i=0;i<labels.length;i++) { Button b=new Button(labels[i]); b.uid=i+1; r.buttons.add(b); }
        Button[] mapping=JoystickBindings.resolveActions(a,r);
        for (int i=0;i<labels.length;i++) assertEquals(i+1,mapping[i].uid);
    }
    @Test public void unrelatedLabelledCommandsCannotBecomeNavigationThroughIds() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=new Remote(); r.name="ID collisions";
        int[] ids={Button.ID_NAV_UP,Button.ID_MENU,Button.ID_SRC}; String[] labels={"POWER","PLEX","MUTE"};
        for (int i=0;i<3;i++) { Button b=new Button(ids[i],labels[i]); b.uid=i+1; r.buttons.add(b); }
        Button[] mapping=JoystickBindings.resolveActions(a,r);
        assertNull(mapping[0]); assertNull(mapping[7]); assertNull(mapping[8]);
    }
    @Test public void unlabelledStandardNavigationIdsStillResolve() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=new Remote(); r.name="Icon controls";
        for (int i=0;i<JoystickBindings.IDS.length;i++) { Button b=new Button(JoystickBindings.IDS[i]); b.uid=i+1; r.buttons.add(b); }
        Button[] mapping=JoystickBindings.resolveActions(a,r);
        for (int i=0;i<mapping.length;i++) assertEquals(i+1,mapping[i].uid);
    }
    @Test public void missingBindingDoesNotRestoreDuplicateControls() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();Remote r=remote();
        JoystickBindings.bind(a,r.name,0,123456);
        Remote projection=JoystickLayout.remainder(a,r,JoystickBindings.resolveActions(a,r));
        assertEquals(1,projection.buttons.size());assertEquals(6,projection.buttons.get(0).uid);
    }
    @Test public void allThreeFragmentModesKeepImportedRemoteData() {
        for (int mode=0;mode<3;mode++) {
            Activity a=Robolectric.buildActivity(Activity.class).setup().get(); a.setTheme(R.style.AppTheme);
            FrameLayout host=new FrameLayout(a); host.setId(R.id.container); a.setContentView(host);
            Remote r=remote(); String json=r.serialize(); JoystickBindings.mode(a,r.name,mode);
            DefaultRemoteFragment f=new DefaultRemoteFragment(); f.prepareForRemote(r);
            a.getFragmentManager().beginTransaction().add(R.id.container,f).commit(); a.getFragmentManager().executePendingTransactions();
            assertNotNull(f.getView()); assertEquals(mode==0 ? 0 : 1,countPads(f.getView()));
            assertEquals(json,r.serialize());
            a.getFragmentManager().beginTransaction().remove(f).commit(); a.getFragmentManager().executePendingTransactions();
        }
    }

    @Test public void sparseImportCompactsDisplayWithoutMutatingSource() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=remote();
        Button other=new Button(0,"MISC"); other.uid=99;other.x=900;other.y=8000;other.w=other.h=100;other.code="38000,23,23";r.buttons.add(other);
        String original=r.serialize();Remote projection=JoystickLayout.remainder(a,r,JoystickBindings.resolveActions(a,r));
        assertEquals(2,projection.buttons.size());
        float density=a.getResources().getDisplayMetrics().density;
        assertTrue(projection.details.h<=128*density);assertEquals(56*density,projection.buttons.get(1).y-projection.buttons.get(0).y,.01);
        assertEquals("38000,23,23",projection.getButton(99).code);assertEquals(original,r.serialize());
    }
    static int countPads(View v) {
        int count=v instanceof JoystickView ? 1 : 0;
        if (v instanceof android.view.ViewGroup) for (int i=0;i<((android.view.ViewGroup)v).getChildCount();i++)
            count+=countPads(((android.view.ViewGroup)v).getChildAt(i));
        return count;
    }
}
