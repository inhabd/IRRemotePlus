/* GPL-3.0-or-later. Native Titan Orbit; no imported coordinates or captions drive layout. */
package org.twinone.irremote.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import java.util.EnumMap;
import org.twinone.irremote.components.NavigationAction;

@android.annotation.SuppressLint("ViewConstructor")
public final class NavigationCluster extends FrameLayout {
    public interface Action {
        void click(int index);
        default void start(int index) { click(index); }
        default void release() { }
        default void cancel() { }
    }
    private static final NavigationAction[] ORDER={
            NavigationAction.HOME,NavigationAction.MENU,NavigationAction.BACK,NavigationAction.INPUT,
            NavigationAction.VOLUME_UP,NavigationAction.VOLUME_DOWN,
            NavigationAction.REWIND,NavigationAction.PLAY,NavigationAction.PAUSE,NavigationAction.FAST_FORWARD};
    private final JoystickView joystick;
    private final EnumMap<NavigationAction,OrbitActionButton> controls=new EnumMap<>(NavigationAction.class);
    private OrbitGeometry geometry;
    private int viewportHeight, geometryWidth, geometryHeight;
    private float geometryDensity;
    public NavigationCluster(Context context,JoystickView joystick,
                             org.twinone.irremote.components.Button[] mapping,Action callback) {
        super(context); this.joystick=joystick; addView(joystick);
        setBackgroundColor(0xff101c25);
        boolean haptic=SettingsActivity.getPreferences(context).getBoolean(
                context.getString(org.twinone.irremote.R.string.pref_key_vibrate),true);
        Action guarded=new Action() {
            public void click(int index) { joystick.cancel(); callback.click(index); }
            public void start(int index) { joystick.cancel(); callback.start(index); }
            public void release() { callback.release(); }
            public void cancel() { callback.cancel(); }
        };
        for (NavigationAction action:ORDER) {
            boolean enabled=action.preferenceIndex<mapping.length && mapping[action.preferenceIndex]!=null;
            OrbitActionButton button=new OrbitActionButton(context,action,enabled,haptic,guarded);
            controls.put(action,button); addView(button);
        }
    }
    public OrbitActionButton getControl(NavigationAction action) { return controls.get(action); }
    public OrbitGeometry getGeometry() { return geometry; }
    public void setViewportHeight(int height) { viewportHeight=height; }
    @Override protected void onMeasure(int widthSpec,int heightSpec) {
        float density=getResources().getDisplayMetrics().density;
        int width=resolveSize((int)(360*density),widthSpec);
        int preferred=(int)Math.max(264*density,Math.min(width*.90f,viewportHeight>0 ? viewportHeight : width*.90f));
        int height=resolveSize(preferred,heightSpec);
        setMeasuredDimension(width,height); ensureGeometry(width,height,density);
        measure(joystick,geometry.joystick);
        for (NavigationAction action:ORDER) measure(controls.get(action),geometry.controls.get(action));
    }
    private void ensureGeometry(int width,int height,float density) {
        if (geometry==null || geometryWidth!=width || geometryHeight!=height || geometryDensity!=density) {
            geometry=new OrbitGeometry(width,height,density);
            geometryWidth=width; geometryHeight=height; geometryDensity=density;
        }
    }
    private void measure(View view,OrbitGeometry.Box box) {
        view.measure(MeasureSpec.makeMeasureSpec(Math.round(box.width()),MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.round(box.height()),MeasureSpec.EXACTLY));
    }
    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom) {
        place(joystick,geometry.joystick);
        for (NavigationAction action:ORDER) place(controls.get(action),geometry.controls.get(action));
    }
    private void place(View view,OrbitGeometry.Box box) {
        int x=Math.round(box.left),y=Math.round(box.top);
        view.layout(x,y,x+view.getMeasuredWidth(),y+view.getMeasuredHeight());
    }
}
