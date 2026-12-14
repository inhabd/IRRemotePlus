package org.twinone.irremote.ui;
import android.app.Activity;
import android.view.MotionEvent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.twinone.irremote.components.*;
import java.util.ArrayList;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class NavigationClusterTest {
    private JoystickView pad(Activity a) {
        return new JoystickView(a,new boolean[]{true,true,true,true,true},false,new JoystickView.Listener(){
            public void start(int d){}public void stop(){}public void confirm(){fail("Satellite cannot send OK");}
        });
    }
    @Test public void satelliteOrderAndIconCaptionsDoNotChangeCommandIdentity() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();ArrayList<Integer> calls=new ArrayList<>();
        NavigationCluster cluster=new NavigationCluster(a,pad(a),JoystickBindings.resolveActions(a,OrbitImportFixture.remote()),calls::add);
        NavigationAction[] order={NavigationAction.HOME,NavigationAction.MENU,NavigationAction.BACK,NavigationAction.INPUT};
        for(NavigationAction action:order) {
            OrbitActionButton button=cluster.getControl(action);assertTrue(button.isEnabled());
            assertNotNull(button.getCompoundDrawables()[1]);button.setText("Decorative caption");button.performClick();
            assertSame(action,button.getAction());assertSame(action,button.getTag());
        }
        assertEquals(java.util.Arrays.asList(6,7,5,8),calls);
    }
    @Test public void missingCommandsStayDisabled() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();
        NavigationCluster cluster=new NavigationCluster(a,pad(a),new Button[15],index->fail());
        for(int i=1;i<cluster.getChildCount();i++)assertFalse(cluster.getChildAt(i).isEnabled());
    }
    @Test public void heldVolumeReleaseDoesNotAlsoClickAndSendTwice() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();int[] clicks={0},starts={0},releases={0};
        NavigationCluster cluster=new NavigationCluster(a,pad(a),JoystickBindings.resolveActions(a,OrbitImportFixture.remote()),new NavigationCluster.Action(){
            public void click(int index){clicks[0]++;}public void start(int index){assertEquals(9,index);starts[0]++;}
            public void release(){releases[0]++;}
        });
        OrbitActionButton volume=cluster.getControl(NavigationAction.VOLUME_UP);volume.layout(0,0,96,96);
        MotionEvent down=MotionEvent.obtain(0,1,0,48,48,0),up=MotionEvent.obtain(0,2,1,48,48,0);
        volume.dispatchTouchEvent(down);volume.dispatchTouchEvent(up);down.recycle();up.recycle();
        assertEquals(1,starts[0]);assertEquals(1,releases[0]);assertEquals(0,clicks[0]);
    }
    @Test public void allFourTransportActionsUseTheirOwnNativeVectorControls() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();ArrayList<Integer> calls=new ArrayList<>();
        NavigationCluster cluster=new NavigationCluster(a,pad(a),JoystickBindings.resolveActions(a,OrbitImportFixture.remote()),calls::add);
        for(NavigationAction action:new NavigationAction[]{NavigationAction.REWIND,NavigationAction.PLAY,NavigationAction.PAUSE,NavigationAction.FAST_FORWARD}) {
            assertNotNull(cluster.getControl(action).getCompoundDrawables()[1]);cluster.getControl(action).performClick();
        }
        assertEquals(java.util.Arrays.asList(11,12,13,14),calls);
    }
}
