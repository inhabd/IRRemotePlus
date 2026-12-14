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
    @Test public void captureSquareNativeReplacementLayout() throws Exception { capture(360,""); }
    @Test @Config(sdk=28,qualifiers="w574dp-h574dp-xhdpi")
    public void captureTitanWidthNativeReplacementLayout() throws Exception { capture(574,"-wide"); }
    private void capture(int widthDp,String suffix) throws Exception {
        Activity a=Robolectric.buildActivity(Activity.class).setup().get();a.setTheme(R.style.AppTheme);
        a.setContentView(R.layout.activity_empty);
        Toolbar toolbar=a.findViewById(org.twinone.androidlib.R.id.androidlib_toolbar);if(toolbar!=null)toolbar.setTitle("LG TV · Titan Orbit");
        Remote remote=OrbitImportFixture.remote();
        String[] extra={"STOP","APPS","SEARCH","EXIT","CH −","CH +","GUIDE","LIVE TV","1","2","3","INFO","4","5","6","CC","7","8","9","LAST","LIST","0","FAV","RED","GREEN","YELLOW","BLUE"};
        remote.buttons.remove(remote.getButton(502));
        for(int i=0;i<extra.length;i++){org.twinone.irremote.components.Button b=new org.twinone.irremote.components.Button(0,extra[i]);b.uid=2000+i;b.x=(i%4)*250;b.y=2000+(i<23 ? i/4 : 6)*200;if(i>=23)b.x=(i-23)*250;b.w=220;b.h=120;b.bg=extra[i].matches("[0-9]") ? org.twinone.irremote.components.Button.BG_TEAL : org.twinone.irremote.components.Button.BG_GREY;b.fg=22;b.setCornerRadius(12);b.setTextSize(14);b.code="38000,20,20";remote.buttons.add(b);}
        JoystickBindings.mode(a,remote.name,2);
        DefaultRemoteFragment f=new DefaultRemoteFragment();f.prepareForRemote(remote);
        a.getFragmentManager().beginTransaction().add(R.id.container,f).commit();a.getFragmentManager().executePendingTransactions();
        View content=((android.view.ViewGroup)a.findViewById(android.R.id.content)).getChildAt(0);
        int pixels=Math.round(widthDp*a.getResources().getDisplayMetrics().density);
        content.measure(View.MeasureSpec.makeMeasureSpec(pixels,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(pixels,View.MeasureSpec.EXACTLY));
        content.layout(0,0,pixels,pixels);org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
        Bitmap bitmap=Bitmap.createBitmap(pixels,pixels,Bitmap.Config.ARGB_8888);content.draw(new Canvas(bitmap));
        File file=new File("build/reports/titan-orbit-square"+suffix+".png");file.getParentFile().mkdirs();
        try(FileOutputStream out=new FileOutputStream(file)){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
        android.view.View full=((android.widget.ScrollView)f.getView()).getChildAt(0);
        Bitmap all=Bitmap.createBitmap(pixels,full.getHeight(),Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(all);canvas.drawColor(0xff303030);full.draw(canvas);
        try(FileOutputStream out=new FileOutputStream("build/reports/titan-orbit-full"+suffix+".png")){assertTrue(all.compress(Bitmap.CompressFormat.PNG,100,out));}
        assertEquals(bitmap.getWidth(),bitmap.getHeight());assertTrue(file.length()>4000);
    }
}
