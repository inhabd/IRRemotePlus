package org.twinone.irremote.ui;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import androidx.appcompat.widget.Toolbar;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.twinone.irremote.R;
import org.twinone.irremote.components.JoystickBindings;
import org.twinone.irremote.components.Remote;
import java.io.File;
import java.io.FileOutputStream;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28,qualifiers="w360dp-h360dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class OrbitScreenshotTest {
    @Test public void captureSquareNativeReplacementLayout() throws Exception {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();a.setTheme(R.style.AppTheme);
        a.setContentView(R.layout.activity_empty);
        Toolbar toolbar=a.findViewById(org.twinone.androidlib.R.id.androidlib_toolbar);if(toolbar!=null)toolbar.setTitle("LG TV · Titan Orbit");
        Remote remote=OrbitImportFixture.remote();JoystickBindings.mode(a,remote.name,2);
        DefaultRemoteFragment f=new DefaultRemoteFragment();f.prepareForRemote(remote);
        a.getFragmentManager().beginTransaction().add(R.id.container,f).commit();a.getFragmentManager().executePendingTransactions();
        View content=((android.view.ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);
        int pixels=Math.round(360*a.getResources().getDisplayMetrics().density);
        content.measure(View.MeasureSpec.makeMeasureSpec(pixels,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(pixels,View.MeasureSpec.EXACTLY));
        content.layout(0,0,pixels,pixels);org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        Bitmap bitmap=Bitmap.createBitmap(pixels,pixels,Bitmap.Config.ARGB_8888);content.draw(new Canvas(bitmap));
        File file=new File("build/reports/titan-orbit-square.png");file.getParentFile().mkdirs();
        try(FileOutputStream out=new FileOutputStream(file)){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
        assertEquals(bitmap.getWidth(),bitmap.getHeight());assertTrue(file.length()>4000);
    }
}
