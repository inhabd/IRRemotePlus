/* GPL-3.0-or-later. Replacement is a display projection, never a rewrite of an import. */
package org.twinone.irremote.ui;

import android.content.Context;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.twinone.irremote.components.Button;
import org.twinone.irremote.components.Remote;
import org.twinone.irremote.components.JoystickBindings;

public final class JoystickLayout {
    private JoystickLayout() { }
    public static Set<Integer> representedUids(Remote original,Button[] mapping) {
        Set<Integer> represented=new HashSet<>();
        for (Button button:mapping) if (button!=null) represented.add(button.uid);
        for (Button button:original.buttons)
            if (JoystickBindings.infer(button)!=null) represented.add(button.uid);
        return represented;
    }
    public static Remote remainder(Context context,Remote original,Button[] mapping) {
        Set<Integer> represented=representedUids(original,mapping);
        Remote projection=Remote.deserialize(original.serialize());
        Iterator<Button> iterator=projection.buttons.iterator();
        while (iterator.hasNext()) if (represented.contains(iterator.next().uid)) iterator.remove();
        if (projection.buttons.isEmpty()) { projection.details.w=0; projection.details.h=0; return projection; }
        float minX=Float.MAX_VALUE,minY=Float.MAX_VALUE,maxX=0,maxY=0;
        for (Button b:projection.buttons) {
            minX=Math.min(minX,b.x); minY=Math.min(minY,b.y);
            maxX=Math.max(maxX,b.x+b.w); maxY=Math.max(maxY,b.y+b.h);
        }
        for (Button b:projection.buttons) { b.x-=minX; b.y-=minY; }
        projection.details.w=(int)Math.ceil(maxX-minX);
        projection.details.h=(int)Math.ceil(maxY-minY);
        projection.details.organize=false;
        return projection;
    }
}
