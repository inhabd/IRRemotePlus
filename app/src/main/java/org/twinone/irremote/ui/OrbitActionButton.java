/* GPL-3.0-or-later. A native circular button with immutable command semantics. */
package org.twinone.irremote.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.content.res.AppCompatResources;
import org.twinone.irremote.components.NavigationAction;

@android.annotation.SuppressLint("ViewConstructor")
public final class OrbitActionButton extends AppCompatButton {
    private final NavigationAction action;
    private final NavigationCluster.Action callback;
    private final boolean haptic;
    private int pointer=-1;
    private boolean suppressClick;
    public OrbitActionButton(Context context,NavigationAction action,boolean enabled,boolean haptic,NavigationCluster.Action callback) {
        super(context); this.action=action; this.callback=callback; this.haptic=haptic;
        setTag(action); setText(action.label); setContentDescription(action.label);
        setAllCaps(false); setTextSize(11); setTextColor(0xfff3f7fa); setGravity(Gravity.CENTER);
        setMinWidth(0); setMinHeight(0); setMinimumWidth(0); setMinimumHeight(0);
        setPadding(dp(2),dp(2),dp(2),dp(2)); setIncludeFontPadding(false);
        setSingleLine(true); setEllipsize(android.text.TextUtils.TruncateAt.END);
        Drawable icon=AppCompatResources.getDrawable(context,action.icon);
        icon.setBounds(0,0,dp(20),dp(20));
        setCompoundDrawables(null,icon,null,null); setCompoundDrawablePadding(dp(2));
        StateListDrawable states=new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},background(0xff426e85));
        states.addState(new int[]{},background(0xff223744));
        setBackground(states); setEnabled(enabled); setAlpha(enabled ? 1f : .38f);
        setClickable(true); setFocusable(true);
    }
    private int dp(float value) { return Math.round(value*getResources().getDisplayMetrics().density); }
    private GradientDrawable background(int color) {
        GradientDrawable d=new GradientDrawable(); d.setShape(GradientDrawable.OVAL);
        d.setColor(color); d.setStroke(dp(1),0xff587d8f); return d;
    }
    public NavigationAction getAction() { return action; }
    private boolean inside(float x,float y,float margin) {
        return Math.hypot(x-getWidth()/2f,y-getHeight()/2f)<=Math.min(getWidth(),getHeight())/2f+margin;
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        int type=event.getActionMasked();
        if (type==MotionEvent.ACTION_DOWN && !inside(event.getX(),event.getY(),0)) return false;
        if (!isEnabled() || !action.repeatable) return super.onTouchEvent(event);
        if (type==MotionEvent.ACTION_DOWN) {
            pointer=event.getPointerId(0); setPressed(true);
            if (getParent()!=null) getParent().requestDisallowInterceptTouchEvent(true);
            callback.start(action.preferenceIndex);
            if (haptic) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            return true;
        }
        if (pointer<0) return true;
        int index=event.findPointerIndex(pointer);
        if (type==MotionEvent.ACTION_CANCEL || index<0
                || (type==MotionEvent.ACTION_POINTER_UP && event.getPointerId(event.getActionIndex())==pointer)) {
            cancelHold(); return true;
        }
        if (type==MotionEvent.ACTION_MOVE && !inside(event.getX(index),event.getY(index),dp(8))) {
            cancelHold(); return true;
        }
        if (type==MotionEvent.ACTION_UP) {
            boolean valid=inside(event.getX(index),event.getY(index),dp(8));
            pointer=-1; setPressed(false);
            if (getParent()!=null) getParent().requestDisallowInterceptTouchEvent(false);
            if (valid) {
                callback.release(); suppressClick=true;
                try { performClick(); } finally { suppressClick=false; }
            } else callback.cancel();
        }
        return true;
    }
    @Override public boolean performClick() {
        super.performClick();
        if (isEnabled() && !suppressClick) callback.click(action.preferenceIndex);
        return true;
    }
    private void cancelHold() {
        if (pointer>=0) callback.cancel();
        pointer=-1; setPressed(false);
        if (getParent()!=null) getParent().requestDisallowInterceptTouchEvent(false);
    }
    @Override protected void onDetachedFromWindow() { cancelHold(); super.onDetachedFromWindow(); }
    @Override public void onWindowFocusChanged(boolean focus) { super.onWindowFocusChanged(focus); if (!focus) cancelHold(); }
}
