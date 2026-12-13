package org.twinone.irremote.ui;

import android.view.View;
import android.graphics.RectF;
import org.twinone.irremote.components.Button;
import org.twinone.irremote.components.Remote;

/** Replace the navigation region only when it does not cover another control. */
public final class JoystickLayout {
    private JoystickLayout() { }
    public static boolean replace(Remote remote, RemoteView view, Button[] bindings, JoystickView joystick) {
        RectF bounds=null;
        java.util.HashSet<Integer> uids=new java.util.HashSet<>();
        for (Button b : bindings) {
            if (b==null || b.w<=0 || b.h<=0 || !uids.add(b.uid)) return false;
            RectF area=new RectF(b.x,b.y,b.x+b.w,b.y+b.h);
            if (bounds==null) bounds=area; else bounds.union(area);
        }
        for (Button b : remote.buttons)
            if (!uids.contains(b.uid) && RectF.intersects(bounds,new RectF(b.x,b.y,b.x+b.w,b.y+b.h))) return false;
        for (int uid : uids) view.findButtonViewById(uid).setVisibility(View.INVISIBLE);
        view.addView(joystick, new android.widget.RelativeLayout.LayoutParams((int)Math.ceil(bounds.width()),(int)Math.ceil(bounds.height())));
        joystick.setX(bounds.left); joystick.setY(bounds.top);
        return true;
    }
}
