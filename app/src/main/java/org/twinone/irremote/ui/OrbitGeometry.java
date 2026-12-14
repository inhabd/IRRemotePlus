/* GPL-3.0-or-later. Compact controls sized in dp and placed from the viewport. */
package org.twinone.irremote.ui;
import java.util.EnumMap;
import org.twinone.irremote.components.NavigationAction;
public final class OrbitGeometry {
    public static final class Box {
        public final float left,top,right,bottom;
        Box(float x,float y,float w,float h){left=x;top=y;right=x+w;bottom=y+h;}
        public float width(){return right-left;} public float height(){return bottom-top;}
        public float cx(){return (left+right)/2;} public float cy(){return (top+bottom)/2;}
    }
    public final Box joystick;
    public final float hitRadius,orbitRadius,gap;
    public final EnumMap<NavigationAction,Box> controls=new EnumMap<>(NavigationAction.class);
    public OrbitGeometry(float width,float height,float density){
        gap=8*density;
        float target=48*density, satellite=56*density, rail=64*density;
        float mainRight=width-gap-rail-gap;
        float mainTop=target+2*gap, mainBottom=height-target-2*gap;
        boolean wide=width/density>=432;
        float cx=wide ? width*.60f : (gap+mainRight)/2;
        float cy=wide ? (height-target-gap)/2 : (mainTop+mainBottom)/2;
        float offsetX=wide ? mainRight-satellite/2-cx : (mainRight-gap-satellite)/2;
        float offsetY=wide ? cy-gap-satellite/2 : (mainBottom-mainTop-satellite)/2;
        hitRadius=wide ? Math.min(110*density,Math.min(mainRight-cx,
                (float)Math.hypot(offsetX,offsetY)-satellite/2-gap))
                : Math.min(92*density,Math.min((mainBottom-mainTop)/2,
                (float)Math.hypot(offsetX,offsetY)-satellite/2-gap));
        float side=hitRadius/.506f;
        joystick=new Box(cx-side/2,cy-side/2,side,side);
        orbitRadius=hitRadius+satellite/2+gap;

        circle(NavigationAction.HOME,cx-offsetX,cy-offsetY,satellite);
        circle(NavigationAction.MENU,cx+offsetX,cy-offsetY,satellite);
        circle(NavigationAction.BACK,cx-offsetX,cy+offsetY,satellite);
        circle(NavigationAction.INPUT,cx+offsetX,cy+offsetY,satellite);
        controls.put(NavigationAction.POWER,new Box(gap,gap,88*density,target));
        float railX=width-gap-rail;
        controls.put(NavigationAction.VOLUME_UP,new Box(railX,cy-target*1.5f-gap,rail,target));
        controls.put(NavigationAction.VOLUME_DOWN,new Box(railX,cy-target/2,rail,target));
        controls.put(NavigationAction.MUTE,new Box(railX,cy+target/2+gap,rail,target));
        NavigationAction[] media={NavigationAction.REWIND,NavigationAction.PLAY,NavigationAction.PAUSE,NavigationAction.FAST_FORWARD};
        float cell=(width-5*gap)/4;
        for(int i=0;i<media.length;i++) controls.put(media[i],new Box(gap+i*(cell+gap),height-gap-target,cell,target));
    }
    private void circle(NavigationAction a,float x,float y,float diameter){controls.put(a,new Box(x-diameter/2,y-diameter/2,diameter,diameter));}
}
