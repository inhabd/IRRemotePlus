package org.twinone.irremote.ui;
import org.junit.Test;
import org.twinone.irremote.components.NavigationAction;
import static org.junit.Assert.*;
import java.util.ArrayList;
public class OrbitGeometryTest {
    @Test public void squareViewportsHaveSeparatedPracticalTouchTargets() {
        float[][] sizes={{320,264},{360,304},{393,337},{432,376},{360,360},{480,320}};
        for(float density:new float[]{1,2,3}) for(float[] size:sizes) {
            float w=size[0]*density,h=size[1]*density; OrbitGeometry g=new OrbitGeometry(w,h,density);
            ArrayList<OrbitGeometry.Box> boxes=new ArrayList<>(g.controls.values());
            for(OrbitGeometry.Box b:boxes) {
                assertTrue(b.width()>=48*density-.01); assertEquals(b.width(),b.height(),.01);
                assertTrue(b.left>=0 && b.top>=0 && b.right<=w+.01 && b.bottom<=h+.01);
                assertTrue(Math.hypot(b.cx()-g.joystick.cx(),b.cy()-g.joystick.cy())>=g.hitRadius+b.width()/2+g.gap-.02);
            }
            for(int i=0;i<boxes.size();i++) for(int j=i+1;j<boxes.size();j++) {
                OrbitGeometry.Box a=boxes.get(i),b=boxes.get(j);
                assertTrue(Math.hypot(a.cx()-b.cx(),a.cy()-b.cy())>=a.width()/2+b.width()/2+g.gap-.02);
            }
            assertTrue(g.controls.get(NavigationAction.HOME).cx()<g.joystick.cx());
            assertTrue(g.controls.get(NavigationAction.HOME).cy()<g.joystick.cy());
            assertTrue(g.controls.get(NavigationAction.MENU).cx()>g.joystick.cx());
            assertTrue(g.controls.get(NavigationAction.MENU).cy()<g.joystick.cy());
            assertTrue(g.controls.get(NavigationAction.BACK).cx()<g.joystick.cx());
            assertTrue(g.controls.get(NavigationAction.BACK).cy()>g.joystick.cy());
            OrbitGeometry.Box up=g.controls.get(NavigationAction.VOLUME_UP),down=g.controls.get(NavigationAction.VOLUME_DOWN);
            assertEquals(up.cx(),down.cx(),.01); assertTrue(up.cy()<down.cy()); assertTrue(up.left>g.joystick.right);
        }
    }
}
