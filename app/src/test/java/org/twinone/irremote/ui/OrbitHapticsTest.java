package org.twinone.irremote.ui;
import android.app.Activity;
import android.content.Context;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class OrbitHapticsTest {
    static class FeedbackPad extends JoystickView {
        int haptics;
        FeedbackPad(Context c,boolean enabled,Listener listener){super(c,new boolean[]{true,true,true,true,true},enabled,listener);}
        @Override public boolean performHapticFeedback(int feedback){haptics++;return true;}
    }
    @Test public void okHasOneHapticAndOneCommand(){runCenter(true,1);}
    @Test public void disabledFeedbackKeepsSingleOkCommandWithoutHaptic(){runCenter(false,0);}
    private void runCenter(boolean enabled,int expected) {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get(); int[] sends={0};
        FeedbackPad pad=new FeedbackPad(a,enabled,new JoystickView.Listener(){
            public void start(int d){fail("OK must not transmit direction");}
            public void stop(){} public void confirm(){sends[0]++;}
        });
        FrameLayout host=new FrameLayout(a); a.setContentView(host); host.addView(pad); pad.layout(0,0,300,300);
        MotionEvent down=MotionEvent.obtain(0,1,0,150,150,0),up=MotionEvent.obtain(0,2,1,150,150,0);
        pad.dispatchTouchEvent(down);pad.dispatchTouchEvent(up);down.recycle();up.recycle();
        assertEquals(1,sends[0]);assertEquals(expected,pad.haptics);
    }
}
