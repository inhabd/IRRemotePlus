package org.twinone.irremote.ui;

import android.app.Activity;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.ArrayList;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class JoystickTest {
    static class Fixture implements JoystickView.Listener {
        ArrayList<Integer> directions=new ArrayList<>(); int stops, confirms;
        ArrayList<Integer> releases=new ArrayList<>();
        JoystickView pad;
        Fixture() { this(new boolean[]{true,true,true,true,true}); }
        Fixture(boolean[] enabled) {
            Activity activity=Robolectric.buildActivity(Activity.class).setup().get();
            FrameLayout parent=new FrameLayout(activity); activity.setContentView(parent);
            pad=new JoystickView(activity,enabled,false,this); parent.addView(pad); pad.layout(0,0,300,300);
        }
        public void start(int direction) { directions.add(direction); }
        public void stop() { stops++; }
        public void release(int direction) { releases.add(direction); stops++; }
        public void confirm() { confirms++; }
        void touch(int action,float x,float y) {
            MotionEvent event=MotionEvent.obtain(0,1,action,x,y,0);
            assertTrue(pad.dispatchTouchEvent(event)); event.recycle();
        }
    }
    @Test public void centerTapSendsOneOkWithoutStartingDirections() {
        Fixture f=new Fixture(); f.touch(0,150,150); f.touch(1,150,150);
        assertEquals(1,f.confirms); assertEquals(0,f.stops); assertTrue(f.directions.isEmpty());
    }
    @Test public void allFourOuterEdgesAreSingleStepTapTargets() {
        int[][] coordinates={{150,0},{150,300},{0,150},{300,150}};
        for (int i=0;i<4;i++) {
            Fixture f=new Fixture(); f.touch(0,coordinates[i][0],coordinates[i][1]); f.touch(1,coordinates[i][0],coordinates[i][1]);
            assertEquals(java.util.Arrays.asList(i),f.directions); assertEquals(java.util.Arrays.asList(i),f.releases);
            assertEquals(0,f.confirms);
        }
    }
    @Test public void batchedDragExcursionCannotBecomeOk() {
        Fixture f=new Fixture(); f.touch(0,150,150);
        MotionEvent move=MotionEvent.obtain(0,10,MotionEvent.ACTION_MOVE,35,150,0);
        move.addBatch(20,150,150,1,1,0);
        assertTrue(f.pad.dispatchTouchEvent(move)); move.recycle(); f.touch(1,150,150);
        assertEquals(0,f.confirms);
    }
    @Test public void fastCenterToEdgeGestureWithoutMoveEventSendsDirectionNotOk() {
        Fixture f=new Fixture(); f.touch(0,150,150); f.touch(1,35,150);
        assertEquals(java.util.Arrays.asList(2),f.directions); assertEquals(java.util.Arrays.asList(2),f.releases);
        assertEquals(0,f.confirms);
    }
    @Test public void holdChangesDirectionWithoutRestartingForEveryMove() {
        Fixture f=new Fixture(); f.touch(0,150,150); f.touch(2,150,35); f.touch(2,150,35);
        assertEquals(java.util.Arrays.asList(0),f.directions);
        f.touch(2,265,150); assertEquals(java.util.Arrays.asList(0,3),f.directions); assertEquals(1,f.stops);
        f.touch(1,265,150); assertEquals(2,f.stops); assertEquals(0,f.confirms);
    }
    @Test public void returningToDeadZoneStopsAndNeverClicksOkAfterDrag() {
        Fixture f=new Fixture(); f.touch(0,35,150); f.touch(2,150,150); f.touch(1,150,150);
        assertEquals(java.util.Arrays.asList(2),f.directions); assertEquals(1,f.stops); assertEquals(0,f.confirms);
    }
    @Test public void cancelAndFocusLossStopWithoutConfirm() {
        Fixture f=new Fixture(); f.touch(0,150,35); f.touch(3,150,35);
        assertEquals(1,f.stops); assertEquals(0,f.confirms);
        f.touch(0,150,265); f.pad.onWindowFocusChanged(false); f.pad.cancel();
        assertEquals(2,f.stops); assertEquals(0,f.confirms);
    }
    @Test public void draggingOutsideStops() {
        Fixture f=new Fixture(); f.touch(0,150,35); f.touch(2,900,900); f.touch(1,900,900);
        assertEquals(1,f.stops); assertEquals(0,f.confirms);
    }
    @Test public void diagonalJitterDoesNotChatterBetweenDirections() {
        Fixture f=new Fixture(); f.touch(0,150,35); f.touch(2,80,80); f.touch(2,75,80);
        assertEquals(java.util.Arrays.asList(0),f.directions);
        f.touch(2,35,150); assertEquals(java.util.Arrays.asList(0,2),f.directions);
    }
    @Test public void unavailableDirectionsAndOkDoNotSend() {
        Fixture f=new Fixture(new boolean[]{true,true,false,true,false});
        f.touch(0,35,150); f.touch(1,35,150); assertTrue(f.directions.isEmpty());
        f.touch(0,150,150); f.touch(1,150,150); assertEquals(0,f.confirms);
    }
    @Test public void primaryPointerLiftStopsAndSecondaryPointerCannotContinue() {
        Fixture f=new Fixture(); f.touch(0,150,35);
        MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[2];
        MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[2];
        for (int i=0;i<2;i++) { props[i]=new MotionEvent.PointerProperties(); props[i].id=i;
            coords[i]=new MotionEvent.PointerCoords(); coords[i].x=150; coords[i].y=35; }
        MotionEvent up=MotionEvent.obtain(0,1,MotionEvent.ACTION_POINTER_UP,2,props,coords,0,0,1,1,0,0,0,0);
        assertTrue(f.pad.dispatchTouchEvent(up)); up.recycle(); assertEquals(1,f.stops); assertEquals(0,f.confirms);
    }
    @Test public void accessibilityClickStopsExistingHoldBeforeConfirm() {
        Fixture f=new Fixture(); f.touch(0,150,35); f.pad.performClick();
        assertEquals(1,f.stops); assertEquals(1,f.confirms);
    }
}
