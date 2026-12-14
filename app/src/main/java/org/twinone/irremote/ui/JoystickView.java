/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.HapticFeedbackConstants;

/** Four-way navigation, a neutral dead zone and an intentional center tap for OK. */
@android.annotation.SuppressLint("ViewConstructor") // Programmatic view: bindings and listener are required.
public class JoystickView extends View {
    private static final float[] ANGLES={225,45,135,315}, DX={0,0,-.72f,.72f}, DY={-.72f,.72f,0,0};
    private final android.graphics.drawable.Drawable[] arrows=new android.graphics.drawable.Drawable[4];
    private android.graphics.drawable.Drawable okIcon;
    public interface Listener {
        void start(int direction);
        void stop();
        default void release(int direction) { stop(); }
        void confirm();
    }
    private final Listener listener;
    private final boolean[] available;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds=new RectF();
    private int pointer = -1, direction = -1;
    private boolean centerTap, haptic;
    private float thumbX, thumbY;
    public JoystickView(Context context, boolean[] available, boolean haptic, Listener listener) {
        super(context); this.available = available.clone(); this.listener = listener; this.haptic = haptic;
        setClickable(true); setFocusable(true);
        int[] resources={org.twinone.irremote.R.drawable.orbit_up,org.twinone.irremote.R.drawable.orbit_down,
                org.twinone.irremote.R.drawable.orbit_left,org.twinone.irremote.R.drawable.orbit_right};
        for (int i=0;i<4;i++) arrows[i]=androidx.appcompat.content.res.AppCompatResources.getDrawable(context,resources[i]);
        okIcon=androidx.appcompat.content.res.AppCompatResources.getDrawable(context,org.twinone.irremote.R.drawable.orbit_ok);
        setContentDescription("Navigation joystick. Drag and hold a direction; release to stop. Tap the center for OK.");
    }
    private float radius() { return Math.min(getWidth(), getHeight()) * .46f; }
    private float centerRadius() {
        return Math.min(radius() * .48f,Math.max(24*getResources().getDisplayMetrics().density,radius() * .31f));
    }
    private void icon(Canvas canvas,android.graphics.drawable.Drawable drawable,float cx,float cy,float half) {
        drawable.setBounds(Math.round(cx-half),Math.round(cy-half),Math.round(cx+half),Math.round(cy+half)); drawable.draw(canvas);
    }
    @Override protected void onMeasure(int width, int height) {
        int size = (int)(240 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(resolveSize(size, width), resolveSize(size, height));
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float x = getWidth()/2f, y = getHeight()/2f, r = radius();
        paint.setStyle(Paint.Style.FILL); paint.setColor(0xff253640); canvas.drawCircle(x,y,r,paint);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(r*.025f); paint.setColor(0xff63808e);
        canvas.drawCircle(x,y,r,paint);
        if (direction >= 0) {
            paint.setStrokeWidth(r*.14f); paint.setColor(0xff819dff);
            arcBounds.set(x-r*.87f,y-r*.87f,x+r*.87f,y+r*.87f);
            canvas.drawArc(arcBounds,ANGLES[direction],90,false,paint);
        }
        paint.setStyle(Paint.Style.FILL); paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(r*.28f);
        for (int i=0;i<4;i++) {
            float bx=x+DX[i]*r, by=y+DY[i]*r;
            float halfWidth=r*(i<2 ? .34f : .23f), halfHeight=r*(i<2 ? .23f : .34f);
            arcBounds.set(bx-halfWidth,by-halfHeight,bx+halfWidth,by+halfHeight);
            paint.setColor(!available[i] ? 0xff2d3941 : direction==i ? 0xff526cdd : 0xff354f60);
            canvas.drawRoundRect(arcBounds,r*.12f,r*.12f,paint);
            paint.setColor(available[i] ? 0xffe5edf2 : 0xff607078);
            icon(canvas,arrows[i],x+DX[i]*r,y+DY[i]*r,r*.14f);
        }
        paint.setColor(available[4] ? 0xff465fe0 : 0xff45515b);
        canvas.drawCircle(x,y,centerRadius(),paint);
        paint.setColor(0xffffffff); paint.setTextSize(r*.23f);
        float center=centerRadius();
        icon(canvas,okIcon,x,y-center*.22f,center*.42f);
        paint.setTextSize(Math.max(10*getResources().getDisplayMetrics().density,center*.4f));
        canvas.drawText("OK",x,y+center*.62f,paint);
        if (direction>=0) {
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(r*.04f); paint.setColor(0xffb1c0ff);
            canvas.drawCircle(x+thumbX,y+thumbY,r*.23f,paint); paint.setStyle(Paint.Style.FILL);
        }
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            float dx=event.getX()-getWidth()/2f, dy=event.getY()-getHeight()/2f;
            if (Math.hypot(dx,dy)>radius()*1.10f) return false;
            cancel(); pointer=event.getPointerId(0); centerTap=Math.hypot(dx,dy)<=centerRadius();
            if (getParent()!=null) getParent().requestDisallowInterceptTouchEvent(true);
            update(event.getX(),event.getY()); return true;
        }
        if (pointer < 0) return false;
        int index=event.findPointerIndex(pointer);
        if (action == MotionEvent.ACTION_CANCEL || index < 0) { cancel(); return true; }
        // Android may batch a drag away and back into one MotionEvent. Historical
        // excursions disarm OK without replaying stale directional commands.
        for (int h=0;h<event.getHistorySize();h++)
            if (Math.hypot(event.getHistoricalX(index,h)-getWidth()/2f,
                    event.getHistoricalY(index,h)-getHeight()/2f)>centerRadius()) centerTap=false;
        if (action == MotionEvent.ACTION_UP || (action == MotionEvent.ACTION_POINTER_UP
                && event.getPointerId(event.getActionIndex()) == pointer)) {
            if (action==MotionEvent.ACTION_UP) update(event.getX(index),event.getY(index));
            boolean click=action==MotionEvent.ACTION_UP && centerTap
                    && Math.hypot(event.getX(index)-getWidth()/2f,event.getY(index)-getHeight()/2f)<=centerRadius();
            if (action==MotionEvent.ACTION_UP && direction>=0
                    && Math.hypot(event.getX(index)-getWidth()/2f,event.getY(index)-getHeight()/2f)<=radius()*1.20f) {
                int released=direction; direction=-1; listener.release(released);
            }
            cancel(); if (click) performClick(); return true;
        }
        if (action == MotionEvent.ACTION_MOVE) update(event.getX(index),event.getY(index));
        return true;
    }
    private void update(float x, float y) {
        float dx=x-getWidth()/2f, dy=y-getHeight()/2f, r=radius();
        double distance=Math.hypot(dx,dy);
        int next=-1;
        if (distance>centerRadius()) centerTap=false;
        if (distance>centerRadius() && distance<=r*1.20f) {
            // Hysteresis keeps small diagonal-boundary jitter from changing axes.
            boolean vertical=Math.abs(dy)>=Math.abs(dx);
            if (direction>=0 && Math.abs(Math.abs(dx)-Math.abs(dy))<r*.10f) vertical=direction<2;
            next=vertical ? (dy<0 ? 0 : 1) : (dx<0 ? 2 : 3);
            if (!available[next]) next=-1;
        }
        if (next != direction) {
            if (direction>=0) listener.stop();
            direction=next;
            if (direction>=0) {
                listener.start(direction);
                if (haptic) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            }
        }
        float factor=distance==0 ? 0 : (float)Math.min(1,r*.42f/distance);
        thumbX=dx*factor; thumbY=dy*factor; invalidate();
    }
    @Override public boolean performClick() {
        super.performClick(); cancel();
        if (available[4]) {
            if (haptic) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            listener.confirm();
        }
        return true;
    }
    public void cancel() {
        if (direction>=0) listener.stop();
        direction=-1; pointer=-1; centerTap=false; thumbX=thumbY=0;
        if (getParent()!=null) getParent().requestDisallowInterceptTouchEvent(false);
        invalidate();
    }
    @Override protected void onDetachedFromWindow() { cancel(); super.onDetachedFromWindow(); }
    @Override public void onWindowFocusChanged(boolean focused) { super.onWindowFocusChanged(focused); if (!focused) cancel(); }
    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility); if (visibility!=VISIBLE && listener!=null) cancel();
    }
}
