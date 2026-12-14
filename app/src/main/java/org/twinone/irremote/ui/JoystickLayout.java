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

        // Pack only the display clone. Sparse coordinates left by removed navigation
        // must not create empty screens between Power, Mute and the keypad.
        float density=context.getResources().getDisplayMetrics().density;
        float width=context.getResources().getDisplayMetrics().widthPixels;
        float gap=8*density,cell=(width-5*gap)/4,height=48*density;
        java.util.Collections.sort(projection.buttons,(a,b)-> {
            int row=Float.compare(a.y,b.y);
            return row!=0 ? row : Float.compare(a.x,b.x);
        });
        int row=0,column=0; float sourceY=projection.buttons.get(0).y;
        float rowTolerance=Math.max(1,projection.buttons.get(0).h*.4f);
        for (int i=0;i<projection.buttons.size();i++) {
            Button b=projection.buttons.get(i);
            if (i>0 && (b.y-sourceY>rowTolerance || column==4)) { row++;column=0;sourceY=b.y; }
            b.x=gap+column++*(cell+gap); b.y=gap+row*(height+gap);
            b.w=cell; b.h=height;
            b.setTextSize((int)Math.min(16,Math.max(12,b.getTextSize())));
        }
        projection.details.w=Math.round(width);
        projection.details.h=Math.round(gap+(row+1)*(height+gap));
        projection.details.organize=false;
        return projection;
    }
}
