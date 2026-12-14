package org.twinone.irremote.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import org.twinone.irremote.R;
import org.twinone.irremote.components.Button;
import org.twinone.irremote.components.Remote;
import org.twinone.irremote.components.JoystickBindings;
import org.twinone.irremote.components.NavigationAction;
import org.twinone.irremote.components.TransmitOnTouchListener;
import org.twinone.irremote.ir.io.IrDiagnostics;

public class DefaultRemoteFragment extends BaseRemoteFragment {
    private TransmitOnTouchListener touch;
    private JoystickView joystick;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (getTransmitter()==null) return;
        SharedPreferences preferences=SettingsActivity.getPreferences(getActivity());
        boolean haptic=preferences.getBoolean(getString(R.string.pref_key_vibrate),
                getResources().getBoolean(R.bool.pref_def_vibrate));
        touch=new TransmitOnTouchListener(getTransmitter()); touch.setHapticFeedbackEnabled(haptic);
    }
    @Override public View onCreateView(android.view.LayoutInflater inflater,ViewGroup container,Bundle state) {
        View original=super.onCreateView(inflater,container,state);
        if (mRemote==null) return original;
        int mode=JoystickBindings.mode(getActivity(),mRemote.name);
        if (mode==0) return original;
        Button[] actions=JoystickBindings.resolveActions(getActivity(),mRemote);
        StringBuilder description=new StringBuilder();
        for (NavigationAction action:NavigationAction.values()) {
            Button button=actions[action.preferenceIndex];
            if (description.length()>0) description.append("; ");
            description.append(action.key).append('=').append(button==null ? "unmapped" : button.text+" (uid "+button.uid+")");
        }
        IrDiagnostics.environment("navigationBindings",description.toString());
        boolean[] available=new boolean[5];
        for (int i=0;i<5;i++) available[i]=actions[i]!=null;
        boolean haptic=SettingsActivity.getPreferences(getActivity()).getBoolean(getString(R.string.pref_key_vibrate),true);
        joystick=new JoystickView(getActivity(),available,haptic,new JoystickView.Listener() {
            public void start(int index) { send(actions[index],true,NavigationAction.fromPreferenceIndex(index).key); }
            public void stop() { cancelTransmission(); }
            public void release(int index) { if (getTransmitter()!=null) getTransmitter().stopTransmitting(true); }
            public void confirm() { send(actions[4],false,NavigationAction.OK.key); }
        });
        NavigationCluster cluster=new NavigationCluster(getActivity(),joystick,actions,new NavigationCluster.Action() {
            public void click(int index) { send(actions[index],false,NavigationAction.fromPreferenceIndex(index).key); }
            public void start(int index) { send(actions[index],true,NavigationAction.fromPreferenceIndex(index).key); }
            public void release() { if (getTransmitter()!=null) getTransmitter().stopTransmitting(true); }
            public void cancel() { cancelTransmission(); }
        });
        LinearLayout column=new LinearLayout(getActivity()); column.setOrientation(LinearLayout.VERTICAL);
        column.addView(cluster,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        if (mode==2) {
            // Always represent replacement natively, even with missing mappings or
            // overlapping imported geometry. Never fall back to duplicate controls.
            Remote remainder=JoystickLayout.remainder(getActivity(),mRemote,actions);
            if (!remainder.buttons.isEmpty()) {
                RemoteView projected=new RemoteView(getActivity(),remainder);
                for (ButtonView button:projected.getButtons()) bindTouch(button);
                column.addView(projected);
            }
        } else {
            mScroll.removeView(mRemoteView); column.addView(mRemoteView);
        }
        OrbitRemoteScroll root=new OrbitRemoteScroll(getActivity(),cluster);
        root.addView(column); return root;
    }
    private void cancelTransmission() { if (getTransmitter()!=null) getTransmitter().stopTransmitting(false); }
    private void send(Button button,boolean hold,String action) {
        if (button==null || getTransmitter()==null) return;
        try {
            IrDiagnostics.record("navigation action="+action+" mode="+(hold?"hold":"single")
                    +" button="+button.text+" uid="+button.uid+" id="+button.id);
            if (touch!=null) touch.cancel();
            if (hold) getTransmitter().startTransmitting(button.getSignal());
            else getTransmitter().transmit(button.getSignal());
        } catch (RuntimeException error) {
            cancelTransmission(); IrDiagnostics.record("ERROR orbit: "+error.getMessage());
            android.widget.Toast.makeText(getActivity(),"Invalid control code; see diagnostics",android.widget.Toast.LENGTH_SHORT).show();
        }
    }
    private void bindTouch(ButtonView button) {
        button.setOnTouchListener((view,event)->{
            if (event.getActionMasked()==MotionEvent.ACTION_DOWN && joystick!=null) joystick.cancel();
            return touch!=null && touch.onTouch(view,event);
        });
    }
    @Override protected void setupButtons() { super.setupButtons(); for (ButtonView button:mButtons) bindTouch(button); }
    @Override public void onPause() {
        if (joystick!=null) joystick.cancel();
        if (touch!=null) touch.cancel();
        super.onPause();
    }
}
