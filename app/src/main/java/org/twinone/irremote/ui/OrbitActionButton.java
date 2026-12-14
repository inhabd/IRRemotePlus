/* GPL-3.0-or-later. A native remote button with immutable command semantics. */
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
        setTag(action); setText(action==NavigationAction.REWIND ? "Rew" : action==NavigationAction.FAST_FORWARD ? "Fwd" : action.label); setContentDescription(action.label);
        setAllCaps(false); setTextSize(12); setTextColor(0xfff3f7fa); setGravity(Gravity.CENTER);
        setMinWidth(0); setMinHeight(0); setMinimumWidth(0); setMinimumHeight(0);
        setPadding(dp(2),dp(2),dp(2),dp(2)); setIncludeFontPadding(false);
        androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(this,10,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        setSingleLine(true); setEllipsize(android.text.TextUtils.TruncateAt.END);
        Drawable icon=AppCompatResources.getDrawable(context,action.icon);
        icon.setBounds(0,0,dp(20),dp(20));
        setCompoundDrawables(null,icon,null,null); setCompoundDrawablePadding(dp(2));
        StateListDrawable states=new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},background(true));
        states.addState(new int[]{},background(false));
        setBackground(states); setEnabled(enabled); setAlpha(enabled ? 1f : .38f);
        setClickable(true); setFocusable(true);
    }
    private int dp(float value) { return Math.round(value*getResources().getDisplayMetrics().density); }
    private GradientDrawable background(boolean pressed) {
        boolean volume=action==NavigationAction.VOLUME_UP || action==NavigationAction.VOLUME_DOWN;
        boolean power=action==NavigationAction.POWER;
        int top=power ? 0xffed2027 : volume ? 0xffffa000 : 0xff929292;
        int bottom=power ? 0xffcb1219 : volume ? 0xfff08000 : 0xff616161;
        if (pressed) { top=0xff617a89; bottom=0xff465fe0; }
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});
        boolean satellite=action==NavigationAction.HOME || action==NavigationAction.MENU || action==NavigationAction.BACK || action==NavigationAction.INPUT;
        d.setShape(satellite ? GradientDrawable.OVAL : GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(12)); return d;
    }
    public NavigationAction getAction() { return action; }
    private boolean inside(float x,float y,float margin) {
        if (action==NavigationAction.HOME || action==NavigationAction.MENU || action==NavigationAction.BACK || action==NavigationAction.INPUT)
            return Math.hypot(x-getWidth()/2f,y-getHeight()/2f)<=Math.min(getWidth(),getHeight())/2f+margin;
        return x>=-margin && y>=-margin && x<=getWidth()+margin && y<=getHeight()+margin;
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
