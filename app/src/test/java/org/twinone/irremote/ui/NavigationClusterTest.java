package org.twinone.irremote.ui;

import android.app.Activity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.twinone.irremote.components.JoystickBindings;
import java.util.ArrayList;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class NavigationClusterTest {
    @Test public void nativeCornerControlsSendOnlyTheirOwnActions() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();
        org.twinone.irremote.components.Remote remote=JoystickLayoutTest.remote();
        String[] labels={"BACK","HOME","SETTINGS","INPUT"};
        for (int i=0;i<4;i++) { org.twinone.irremote.components.Button b=new org.twinone.irremote.components.Button(labels[i]); b.uid=20+i; remote.buttons.add(b); }
        JoystickView pad=new JoystickView(a,new boolean[]{true,true,true,true,true},false,new JoystickView.Listener(){
            public void start(int d){} public void stop(){} public void confirm(){fail("Auxiliary control cannot send OK");}
        });
        ArrayList<Integer> calls=new ArrayList<>();
        NavigationCluster cluster=new NavigationCluster(a,pad,JoystickBindings.resolveActions(a,remote),calls::add);
        for (int i=1;i<5;i++) { Button button=(Button)cluster.getChildAt(i); assertTrue(button.isEnabled()); button.performClick(); }
        assertEquals(java.util.Arrays.asList(5,6,7,8),calls);
        assertEquals("Settings",((Button)cluster.getChildAt(3)).getText().toString());
    }
    @Test public void missingAuxiliaryCommandsAreDisabled() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();
        JoystickView pad=new JoystickView(a,new boolean[]{true,true,true,true,true},false,new JoystickView.Listener(){
            public void start(int d){} public void stop(){} public void confirm(){}
        });
        NavigationCluster cluster=new NavigationCluster(a,pad,new org.twinone.irremote.components.Button[9],index->fail());
        for (int i=1;i<5;i++) assertFalse(cluster.getChildAt(i).isEnabled());
    }
    @Test public void cornerButtonsLeaveCenterAndCardinalTargetsUncovered() {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();
        JoystickView pad=new JoystickView(a,new boolean[]{true,true,true,true,true},false,new JoystickView.Listener(){
            public void start(int d){} public void stop(){} public void confirm(){}
        });
        NavigationCluster cluster=new NavigationCluster(a,pad,new org.twinone.irremote.components.Button[9],index->{});
        cluster.measure(View.MeasureSpec.makeMeasureSpec(360,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(264,View.MeasureSpec.EXACTLY));
        cluster.layout(0,0,360,264);
        float cx=(pad.getLeft()+pad.getRight())/2f,cy=(pad.getTop()+pad.getBottom())/2f,r=pad.getWidth()*.46f;
        float[][] points={{cx,cy},{cx,cy-r*.72f},{cx,cy+r*.72f},{cx-r*.72f,cy},{cx+r*.72f,cy}};
        for (int i=1;i<5;i++) { View b=cluster.getChildAt(i);
            for (float[] p:points) assertFalse(p[0]>=b.getLeft() && p[0]<b.getRight() && p[1]>=b.getTop() && p[1]<b.getBottom());
        }
    }
}
