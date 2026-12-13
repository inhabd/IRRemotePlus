/* IR Remote Plus additions, GPL-3.0-or-later. */
package org.twinone.irremote.components;

import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Toast;
import org.twinone.irremote.ir.io.Transmitter;
import org.twinone.irremote.ir.io.IrDiagnostics;
import org.twinone.irremote.ui.ButtonView;

public class TransmitOnTouchListener implements View.OnTouchListener {
    private final Transmitter transmitter;
    private View active;
    private int pointer = -1;
    private boolean haptic;
    public TransmitOnTouchListener(Transmitter t) { transmitter = t; }
    public void setHapticFeedbackEnabled(boolean enabled) { haptic = enabled; }
    public boolean isHapticFeedbackEnabled() { return haptic; }

    public boolean onTouch(View view, MotionEvent event) {
        if (!(view instanceof ButtonView) || transmitter == null) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            cancel();
            active = view; pointer = event.getPointerId(0); view.setPressed(true);
            try { transmitter.startTransmitting(((ButtonView) view).getButton().getSignal()); }
            catch (RuntimeException e) {
                IrDiagnostics.record("ERROR " + e.getMessage());
                Toast.makeText(view.getContext(), "Invalid IR code; see diagnostics", Toast.LENGTH_SHORT).show();
                cancel(); return true;
            }
            if (haptic) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            view.getParent().requestDisallowInterceptTouchEvent(true);
        } else if (view == active) {
            int index = event.findPointerIndex(pointer);
            if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP
                    || (action == MotionEvent.ACTION_POINTER_UP && event.getPointerId(event.getActionIndex()) == pointer)) {
                boolean click = action == MotionEvent.ACTION_UP;
                cancel();
                if (click) view.performClick();
            } else if (action == MotionEvent.ACTION_MOVE) {
                int slop = ViewConfiguration.get(view.getContext()).getScaledTouchSlop();
                if (index < 0 || event.getX(index) < -slop || event.getY(index) < -slop
                        || event.getX(index) > view.getWidth() + slop || event.getY(index) > view.getHeight() + slop)
                    cancel();
            }
        }
        return true;
    }

    public void cancel() {
        if (active != null) {
            transmitter.stopTransmitting(false);
            active.setPressed(false);
            if (active.getParent() != null) active.getParent().requestDisallowInterceptTouchEvent(false);
        }
        active = null; pointer = -1;
    }
}
