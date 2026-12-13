package org.twinone.irremote;

import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.twinone.irremote.components.PlusShortcuts;
import org.twinone.irremote.ui.PlusActivity;
import java.util.ArrayList;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class) @Config(sdk=28)
public class PlusUiTest {
    static View text(View view, String label) {
        if (view instanceof TextView && label.contentEquals(((TextView)view).getText())) return view;
        if (view instanceof ViewGroup) for (int i = 0; i < ((ViewGroup)view).getChildCount(); i++) {
            View found = text(((ViewGroup)view).getChildAt(i), label); if (found != null) return found;
        }
        return null;
    }
    static void edits(View view, ArrayList<EditText> result) {
        if (view instanceof EditText) result.add((EditText)view);
        if (view instanceof ViewGroup) for (int i = 0; i < ((ViewGroup)view).getChildCount(); i++)
            edits(((ViewGroup)view).getChildAt(i), result);
    }
    @Test public void shortcutConfigurationValidatesAndPersists() {
        PlusActivity activity = Robolectric.buildActivity(PlusActivity.class).setup().get();
        PlusShortcuts.prefs(activity).edit().clear().commit();
        View root = activity.getWindow().getDecorView();
        for (String name : PlusShortcuts.NAMES) assertNotNull(text(root,name));
        assertNotNull(text(root,"STOP transmission"));
        text(root,"Configure Plex digit and duration").performClick();
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        Dialog dialog = ShadowDialog.getLatestDialog(); assertNotNull(dialog);
        ArrayList<EditText> inputs = new ArrayList<>(); edits(dialog.getWindow().getDecorView(), inputs);
        assertEquals(2, inputs.size());
        assertEquals("1", inputs.get(0).getText().toString()); assertEquals("1500", inputs.get(1).getText().toString());
        inputs.get(0).setText("9"); text(dialog.getWindow().getDecorView(),"Save").performClick();
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertTrue(dialog.isShowing());
        inputs.get(0).setText("8"); inputs.get(1).setText("900");
        text(dialog.getWindow().getDecorView(),"Save").performClick();
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        assertFalse(dialog.isShowing());
        assertEquals(8, PlusShortcuts.prefs(activity).getInt("digit_0",0));
        assertEquals(900, PlusShortcuts.prefs(activity).getInt("duration_0",0));
    }
}
