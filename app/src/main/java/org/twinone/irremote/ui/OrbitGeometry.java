/* GPL-3.0-or-later. All positions are derived from viewport, density and the orbit. */
package org.twinone.irremote.ui;

import java.util.EnumMap;
import org.twinone.irremote.components.NavigationAction;

public final class OrbitGeometry {
    public static final class Box {
        public final float left,top,right,bottom;
        Box(float x,float y,float width,float height) { left=x; top=y; right=x+width; bottom=y+height; }
        public float width() { return right-left; }
        public float height() { return bottom-top; }
        public float cx() { return (left+right)/2; }
        public float cy() { return (top+bottom)/2; }
    }
    public final Box joystick;
    public final float hitRadius, orbitRadius, gap;
    public final EnumMap<NavigationAction,Box> controls=new EnumMap<>(NavigationAction.class);
    public OrbitGeometry(float width,float height,float density) {
        float padding=8*density;
        gap=8*density;
        float target=48*density;
        float satellite=Math.max(target,Math.min(56*density,Math.min(width,height)*.16f));
        float mainRight=width-padding-target-gap;
        float mainBottom=height-padding-target-gap;
        float mainWidth=Math.max(1,mainRight-padding), mainHeight=Math.max(1,mainBottom-padding);
        float extent=Math.min(mainWidth,mainHeight)/2;
        float satelliteRadius=satellite/2;
        // Diagonal satellite centers must clear the joystick's actual DOWN hit circle.
        hitRadius=Math.max(1,(extent-satelliteRadius)*(float)Math.sqrt(2)-satelliteRadius-gap);
        float side=hitRadius/.506f; // JoystickView: .46 * 1.10, including its touch halo.
        float cx=mainRight-extent, cy=padding+mainHeight/2;
        joystick=new Box(cx-side/2,cy-side/2,side,side);
        orbitRadius=hitRadius+satelliteRadius+gap;
        float offset=orbitRadius/(float)Math.sqrt(2);
        circle(NavigationAction.HOME,cx-offset,cy-offset,satellite);
        circle(NavigationAction.MENU,cx+offset,cy-offset,satellite);
        circle(NavigationAction.BACK,cx-offset,cy+offset,satellite);
        circle(NavigationAction.INPUT,cx+offset,cy+offset,satellite);
        float volumeX=width-padding-target/2, volumeOffset=(target+gap)/2;
        circle(NavigationAction.VOLUME_UP,volumeX,cy-volumeOffset,target);
        circle(NavigationAction.VOLUME_DOWN,volumeX,cy+volumeOffset,target);
        NavigationAction[] media={NavigationAction.REWIND,NavigationAction.PLAY,NavigationAction.PAUSE,NavigationAction.FAST_FORWARD};
        float mediaSpace=(width-2*padding-4*target)/3;
        for (int i=0;i<media.length;i++)
            circle(media[i],padding+target/2+i*(target+mediaSpace),height-padding-target/2,target);
    }
    private void circle(NavigationAction action,float cx,float cy,float diameter) {
        controls.put(action,new Box(cx-diameter/2,cy-diameter/2,diameter,diameter));
    }
}
