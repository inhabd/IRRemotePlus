package org.twinone.irremote;

import android.app.Activity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.twinone.irremote.components.Button;
import org.twinone.irremote.components.TransmitOnTouchListener;
import org.twinone.irremote.ir.Signal;
import org.twinone.irremote.ir.io.Transmitter;
import org.twinone.irremote.ui.ButtonView;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class TouchTest {
    static class Recording extends Transmitter {
        int starts, stops, singles;
        Recording(Activity activity) { super(activity); }
        public void setSignal(Signal s) { }
        protected void transmit() { singles++; }
        public void startTransmitting() { starts++; }
        public void stopTransmitting(boolean ignored) { stops++; }
        public boolean hasTransmittedOnce() { return starts > 0; }
        public void pause() { stops++; }
    }
    static class Fixture {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        Recording tx = new Recording(activity);
        TransmitOnTouchListener listener = new TransmitOnTouchListener(tx);
        ButtonView view;
        Fixture() {
            activity.setTheme(R.style.AppTheme);
            FrameLayout parent = new FrameLayout(activity);
            activity.setContentView(parent);
            view = new ButtonView(activity); parent.addView(view); view.layout(0,0,200,200);
            Button b = new Button(17,"1"); b.code = "0000 006d 0001 0000 0015 0100";
            view.setButton(b);
        }
        void event(int action, float x, float y) {
            MotionEvent e = MotionEvent.obtain(0,1,action,x,y,0);
            assertTrue(listener.onTouch(view,e)); e.recycle();
        }
    }
    @Test public void downStartsImmediatelyAndUpStopsWithoutExtraTap() {
        Fixture f = new Fixture(); f.event(MotionEvent.ACTION_DOWN,50,50);
        assertEquals(1,f.tx.starts); assertTrue(f.view.isPressed());
        f.event(MotionEvent.ACTION_UP,50,50);
        assertEquals(1,f.tx.stops); assertEquals(0,f.tx.singles); assertFalse(f.view.isPressed());
    }
    @Test public void cancelAtSameCoordinatesNeverSendsAnotherFrame() {
        Fixture f = new Fixture(); f.event(MotionEvent.ACTION_DOWN,50,50); f.event(MotionEvent.ACTION_CANCEL,50,50);
        assertEquals(1,f.tx.starts); assertEquals(1,f.tx.stops); assertEquals(0,f.tx.singles);
    }
    @Test public void movingOutsideCancelsAndDoesNotRestart() {
        Fixture f = new Fixture(); f.event(MotionEvent.ACTION_DOWN,50,50);
        f.event(MotionEvent.ACTION_MOVE,1000,1000); f.event(MotionEvent.ACTION_MOVE,50,50); f.event(MotionEvent.ACTION_UP,50,50);
        assertEquals(1,f.tx.starts); assertEquals(1,f.tx.stops);
    }
    @Test public void explicitLifecycleCancelStopsPressedView() {
        Fixture f = new Fixture(); f.event(MotionEvent.ACTION_DOWN,50,50); f.listener.cancel(); f.listener.cancel();
        assertEquals(1,f.tx.stops); assertFalse(f.view.isPressed());
    }
    @Test public void noEmitterListenerDoesNotPretendToTransmit() {
        Fixture f = new Fixture(); MotionEvent e = MotionEvent.obtain(0,1,0,50,50,0);
        assertFalse(new TransmitOnTouchListener(null).onTouch(f.view,e)); e.recycle();
    }
}
