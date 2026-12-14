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
import org.twinone.irremote.components.*;
import java.util.*;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class OrbitReplacementTest {
    @Test public void customizedImportReplacesDuplicatesAndPreservesCodesAndPreferences() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); a.setTheme(R.style.AppTheme);
        Remote r=OrbitImportFixture.remote(); String original=r.serialize();
        JoystickBindings.mode(a,r.name,2); JoystickBindings.bind(a,r.name,6,999);
        PlusShortcuts.prefs(a).edit().putInt(PlusKeyboard.prefix(r.name)+29,103).putInt("duration_0",1800).commit();
        Map<String,?> preferences=new HashMap<>(PlusShortcuts.prefs(a).getAll());
        FrameLayout host=new FrameLayout(a); host.setId(R.id.container); a.setContentView(host);
        DefaultRemoteFragment f=new DefaultRemoteFragment(); f.prepareForRemote(r);
        a.getFragmentManager().beginTransaction().add(R.id.container,f).commit(); a.getFragmentManager().executePendingTransactions();
        host.measure(View.MeasureSpec.makeMeasureSpec(720,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(720,View.MeasureSpec.EXACTLY));
        host.layout(0,0,720,720);
        ArrayList<View> views=new ArrayList<>(); collect(f.getView(),views);
        assertEquals(1,views.stream().filter(v->v instanceof JoystickView).count());
        assertEquals(10,views.stream().filter(v->v instanceof OrbitActionButton).count());
        Set<Integer> remaining=new HashSet<>();
        for(View v:views) if(v instanceof ButtonView) {
            Button b=((ButtonView)v).getButton(); remaining.add(b.uid); assertEquals(r.getButton(b.uid).code,b.code);
        }
        assertEquals(new HashSet<>(Arrays.asList(501,502)),remaining);
        assertEquals(original,r.serialize()); assertEquals(preferences,PlusShortcuts.prefs(a).getAll());
        assertEquals(999,JoystickBindings.resolveActions(a,r)[6].uid);
        assertEquals(original,Remote.deserialize(r.serialize()).serialize());
    }
    @Test public void missingManualTargetCannotRestoreDuplicateNavigation() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=OrbitImportFixture.remote();
        JoystickBindings.bind(a,r.name,0,123456);
        Button[] actions=JoystickBindings.resolveActions(a,r); assertNull(actions[0]);
        Remote remainder=JoystickLayout.remainder(a,r,actions); assertEquals(2,remainder.buttons.size());
        for(Button b:remainder.buttons) assertNull(JoystickBindings.infer(b));
    }
    @Test public void decoratedLabelsExplicitKeysAndManualMappingsAreIndependent() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); Remote r=OrbitImportFixture.remote();
        Button[] actions=JoystickBindings.resolveActions(a,r);
        for(NavigationAction action:NavigationAction.values()) assertNotNull(action.key,actions[action.preferenceIndex]);
        assertEquals(107,actions[7].uid);
        Button explicit=new Button("⚙ Preferences"); explicit.uid=77; explicit.action="menu"; explicit.code="38000,20,20"; r.buttons.add(explicit);
        assertEquals(77,JoystickBindings.resolveActions(a,r)[7].uid);
        JoystickBindings.bind(a,r.name,7,107); assertEquals(107,JoystickBindings.resolveActions(a,r)[7].uid);
        assertEquals("38000,20,20",r.getButton(77).code);
        assertEquals("menu",Remote.deserialize(r.serialize()).getButton(77).action);
    }
    static void collect(View v,List<View> out) {
        out.add(v); if(v instanceof android.view.ViewGroup)
            for(int i=0;i<((android.view.ViewGroup)v).getChildCount();i++) collect(((android.view.ViewGroup)v).getChildAt(i),out);
    }
}
