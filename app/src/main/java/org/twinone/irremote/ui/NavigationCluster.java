/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Button;

/** Native corner buttons surround the joystick and remain independent touch targets. */
@android.annotation.SuppressLint("ViewConstructor") // Bound programmatically to a saved remote.
public final class NavigationCluster extends FrameLayout {
    public interface Action { void click(int index); }
    private final JoystickView joystick;
    private final Button[] controls=new Button[4];
    public NavigationCluster(Context context,JoystickView joystick,
                             org.twinone.irremote.components.Button[] mapping,Action action) {
        super(context); this.joystick=joystick; addView(joystick);
        String[] names={"Back","Home","Menu","Input"};
        for (int i=0;i<4;i++) {
            final int index=i+5;
            Button button=new Button(context); controls[i]=button;
            String name=names[i];
            if (i==2 && mapping[index]!=null && mapping[index].text!=null
                    && mapping[index].text.toUpperCase(java.util.Locale.ROOT).startsWith("SETTING")) name="Settings";
            button.setText(name); button.setContentDescription(name); button.setTextSize(12);
            button.setPadding(0,0,0,0); button.setAllCaps(false);
            button.setEnabled(mapping[index]!=null);
            button.setOnClickListener(v->{joystick.cancel(); action.click(index);}); addView(button);
        }
    }
    @Override protected void onMeasure(int widthSpec,int heightSpec) {
        float density=getResources().getDisplayMetrics().density;
        int width=resolveSize((int)(320*density),widthSpec), height=resolveSize((int)(264*density),heightSpec);
        setMeasuredDimension(width,height);
        int size=Math.min((int)(240*density),Math.min(width,height));
        joystick.measure(MeasureSpec.makeMeasureSpec(size,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(size,MeasureSpec.EXACTLY));
        int bw=Math.min((int)(76*density),(int)(width*.30f)), bh=Math.min((int)(48*density),(int)(height*.24f));
        for (Button button:controls) button.measure(MeasureSpec.makeMeasureSpec(bw,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(bh,MeasureSpec.EXACTLY));
    }
    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom) {
        int w=right-left,h=bottom-top,size=joystick.getMeasuredWidth();
        joystick.layout((w-size)/2,(h-size)/2,(w+size)/2,(h+size)/2);
        for (int i=0;i<4;i++) {
            View button=controls[i]; int bw=button.getMeasuredWidth(),bh=button.getMeasuredHeight();
            int x=i%2==0 ? 0 : w-bw, y=i<2 ? 0 : h-bh;
            button.layout(x,y,x+bw,y+bh);
        }
    }
}
