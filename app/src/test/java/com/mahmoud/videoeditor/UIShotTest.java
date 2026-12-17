package com.mahmoud.videoeditor;

import android.graphics.*;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.view.View;
import java.io.FileOutputStream;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowMediaMetadataRetriever;
import org.robolectric.shadows.util.DataSource;

/** Renders the real screens on the host so the layout can be looked at before a build goes out. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "w393dp-h873dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UIShotTest {

  private static void shot(View decor, String name) throws Exception {
    android.util.DisplayMetrics dm = decor.getResources().getDisplayMetrics();
    int w = dm.widthPixels, h = dm.heightPixels;
    decor.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
    decor.layout(0, 0, w, h);
    Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
    decor.draw(new Canvas(out));
    new java.io.File("/tmp/proj/visual").mkdirs();
    try (FileOutputStream f = new FileOutputStream("/tmp/proj/visual/" + name + ".png")) {
      out.compress(Bitmap.CompressFormat.PNG, 100, f);
    }
  }

  @Test public void homeAndEditorScreens() throws Exception {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    View decor = a.getWindow().getDecorView();
    shot(decor, "home-new");

    Uri uri = Uri.parse("content://media/external/video/7");
    DataSource ds = DataSource.toDataSource(a, uri);
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_DURATION, "24000");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH, "1080");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT, "1920");
    for (long us = 0; us <= 24000000L; us += 100000L) {
      Bitmap b = Bitmap.createBitmap(160, 90, Bitmap.Config.ARGB_8888);
      b.eraseColor(Color.rgb((int) (us / 200000), 90, 140));
      ShadowMediaMetadataRetriever.addFrame(ds, us, b);
    }
    a.load(uri, null, null);
    long end = System.currentTimeMillis() + 6000;
    while (System.currentTimeMillis() < end && a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility() != View.VISIBLE) {
      Thread.sleep(50);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    shot(decor, "editor-new");
    // live colour preview: push the three sliders and capture the same frame again
    try {
      java.lang.reflect.Field fb = MainActivity.class.getDeclaredField("adjBBar");
      java.lang.reflect.Field fc = MainActivity.class.getDeclaredField("adjCBar");
      java.lang.reflect.Field fs = MainActivity.class.getDeclaredField("adjSBar");
      fb.setAccessible(true); fc.setAccessible(true); fs.setAccessible(true);
      ((android.widget.SeekBar) fb.get(a)).setProgress(170);
      ((android.widget.SeekBar) fc.get(a)).setProgress(140);
      ((android.widget.SeekBar) fs.get(a)).setProgress(40);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      shot(decor, "editor-live-colour");
    } catch (Throwable t) {
      System.out.println("LIVECOLOUR " + t);
    }
    Assert.assertEquals(View.VISIBLE, a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility());
  }
}
