package org.twinone.irremote.ui;
import org.junit.Test;
import org.twinone.irremote.components.NavigationAction;
import static org.junit.Assert.*;
import java.util.ArrayList;
public class OrbitGeometryTest {
 @Test public void titanWidthMovesNavigationRightAndEnlargesIt() {
  OrbitGeometry g=new OrbitGeometry(574,344,1);
  assertEquals(574*.60f,g.joystick.cx(),.01);
  assertEquals(110,g.hitRadius,.01);
  assertTrue(g.joystick.width()>1.24f*(88/.506f));
  assertTrue(g.controls.get(NavigationAction.BACK).cx()>150);
 }
 @Test public void compactViewportHasSeparatedTargetsAndCorrectOrdering() {
  for(float density:new float[]{1,2,3}) for(float width:new float[]{320,360,393,432,480,574,600,720}) {
   float w=width*density,h=(width>=432 ? 344 : 304)*density;OrbitGeometry g=new OrbitGeometry(w,h,density);
   ArrayList<OrbitGeometry.Box> boxes=new ArrayList<>(g.controls.values());
   for(OrbitGeometry.Box b:boxes){
    assertTrue(b.width()>=48*density-.01);assertTrue(b.height()>=48*density-.01);
    assertTrue(b.left>=0 && b.top>=0 && b.right<=w+.01 && b.bottom<=h+.01);
    float dx=Math.max(b.left,Math.min(g.joystick.cx(),b.right))-g.joystick.cx();
    float dy=Math.max(b.top,Math.min(g.joystick.cy(),b.bottom))-g.joystick.cy();
    // Satellites have circular targets; all other controls use their rectangles.
    boolean circle=Math.abs(b.width()-56*density)<.01 && Math.abs(b.height()-56*density)<.01;
    if(circle)assertTrue(Math.hypot(b.cx()-g.joystick.cx(),b.cy()-g.joystick.cy())>=g.hitRadius+b.width()/2+g.gap-.02);
    else assertTrue(Math.hypot(dx,dy)>=g.hitRadius+g.gap-.02);
   }
   for(int i=0;i<boxes.size();i++)for(int j=i+1;j<boxes.size();j++){
    OrbitGeometry.Box a=boxes.get(i),b=boxes.get(j);
    assertTrue(a.right+g.gap<=b.left+.02 || b.right+g.gap<=a.left+.02 || a.bottom+g.gap<=b.top+.02 || b.bottom+g.gap<=a.top+.02);
   }
   assertTrue(g.controls.get(NavigationAction.HOME).cx()<g.joystick.cx());
   assertTrue(g.controls.get(NavigationAction.MENU).cx()>g.joystick.cx());
   assertTrue(g.controls.get(NavigationAction.HOME).cy()<g.joystick.cy());
   assertTrue(g.controls.get(NavigationAction.BACK).cy()>g.joystick.cy());
   OrbitGeometry.Box up=g.controls.get(NavigationAction.VOLUME_UP),down=g.controls.get(NavigationAction.VOLUME_DOWN);
   assertEquals(up.cx(),down.cx(),.01);assertTrue(up.cy()<down.cy());assertTrue(up.left>g.joystick.right);
  }
 }
}
