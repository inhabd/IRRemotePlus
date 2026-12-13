package org.twinone.irremote.ui;

import android.content.SharedPreferences;
import android.os.Bundle;

import org.twinone.irremote.R;
import org.twinone.irremote.components.TransmitOnTouchListener;

public class DefaultRemoteFragment extends BaseRemoteFragment {

    private TransmitOnTouchListener mTransmitOnTouchListener;
    private JoystickView joystick;

    @Override public void onPause() {
        if (joystick != null) joystick.cancel();
        if (mTransmitOnTouchListener != null) mTransmitOnTouchListener.cancel();
        super.onPause();
    }

    @Override public android.view.View onCreateView(android.view.LayoutInflater inflater, android.view.ViewGroup container, Bundle state) {
        android.view.View original=super.onCreateView(inflater,container,state);
        if (mRemote==null) return original;
        int mode=org.twinone.irremote.components.JoystickBindings.mode(getActivity(),mRemote.name);
        if (mode==0) return original;
        org.twinone.irremote.components.Button[] bindings=org.twinone.irremote.components.JoystickBindings.resolve(getActivity(),mRemote);
        boolean[] available=new boolean[5];
        for (int i=0;i<5;i++) available[i]=bindings[i]!=null;
        boolean haptic=SettingsActivity.getPreferences(getActivity()).getBoolean(getString(R.string.pref_key_vibrate),true);
        joystick=new JoystickView(getActivity(),available,haptic,new JoystickView.Listener() {
            public void start(int direction) { send(bindings[direction],true); }
            public void stop() { if (getTransmitter()!=null) getTransmitter().stopTransmitting(false); }
            public void confirm() { send(bindings[4],false); }
        });
        if (mode==2 && JoystickLayout.replace(mRemote,mRemoteView,bindings,joystick)) return original;
        // Alongside mode or a replacement region that would obscure other buttons.
        mScroll.removeView(mRemoteView);
        android.widget.LinearLayout column=new android.widget.LinearLayout(getActivity());
        column.setOrientation(android.widget.LinearLayout.VERTICAL);
        int size=(int)(240*getResources().getDisplayMetrics().density);
        android.widget.LinearLayout.LayoutParams pad=new android.widget.LinearLayout.LayoutParams(size,size);
        pad.gravity=android.view.Gravity.CENTER_HORIZONTAL;
        column.addView(joystick,pad); column.addView(mRemoteView);
        mScroll.addView(column);
        if (mode==2) android.widget.Toast.makeText(getActivity(),"Joystick shown above the layout: navigation overlaps other controls or needs mapping.",android.widget.Toast.LENGTH_LONG).show();
        return original;
    }

    private void send(org.twinone.irremote.components.Button button, boolean hold) {
        if (button==null || getTransmitter()==null) return;
        try {
            if (mTransmitOnTouchListener!=null) mTransmitOnTouchListener.cancel();
            if (hold) getTransmitter().startTransmitting(button.getSignal());
            else getTransmitter().transmit(button.getSignal());
        } catch (RuntimeException e) {
            getTransmitter().stopTransmitting(false);
            org.twinone.irremote.ir.io.IrDiagnostics.record("ERROR joystick: " + e.getMessage());
            android.widget.Toast.makeText(getActivity(),"Invalid joystick button code; see diagnostics",android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getTransmitter() == null) {
            return;
        }

        SharedPreferences sp = SettingsActivity.getPreferences(getActivity());
        boolean vibrate = sp.getBoolean(getString(R.string.pref_key_vibrate),
                getResources().getBoolean(R.bool.pref_def_vibrate));

        mTransmitOnTouchListener = new TransmitOnTouchListener(getTransmitter());
        mTransmitOnTouchListener.setHapticFeedbackEnabled(vibrate);

    }

    @Override
    protected void setupButtons() {
        super.setupButtons();
        for (ButtonView bv : mButtons) {
            bv.setOnTouchListener((view,event)->{
                if (event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN && joystick!=null) joystick.cancel();
                return mTransmitOnTouchListener!=null && mTransmitOnTouchListener.onTouch(view,event);
            });
        }
    }

}
