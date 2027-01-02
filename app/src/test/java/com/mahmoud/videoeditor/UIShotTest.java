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
      Bitmap b = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888);
      Canvas bc = new Canvas(b);
      // a scene with detail: sky gradient, sun, ground, colour patches and text
      Paint pp = new Paint();
      pp.setShader(new LinearGradient(0, 0, 0, 270, Color.rgb(38, 92, 160), Color.rgb(230, 170, 110), Shader.TileMode.CLAMP));
      bc.drawRect(0, 0, 480, 270, pp);
      pp.setShader(null);
      pp.setColor(Color.rgb(255, 214, 120)); bc.drawCircle(370, 70, 34, pp);
      pp.setColor(Color.rgb(60, 120, 70)); bc.drawRect(0, 190, 480, 270, pp);
      pp.setColor(Color.rgb(200, 60, 60)); bc.drawRect(24, 150, 96, 222, pp);
      pp.setColor(Color.rgb(60, 200, 200)); bc.drawRect(110, 150, 182, 222, pp);
      pp.setColor(Color.WHITE); pp.setTextSize(34); pp.setFakeBoldText(true);
      bc.drawText("moocut", 210, 200, pp);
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
      ((android.widget.SeekBar) fs.get(a)).setProgress(180);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
      shot(decor, "editor-live-colour");
    } catch (Throwable t) {
      System.out.println("LIVECOLOUR " + t);
    }
    Assert.assertEquals(View.VISIBLE, a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility());
  }

  /** The trim panel must offer the second video lane, and say where the lane sits. */
  @Test public void trimPanelShowsLaneButtons() throws Exception {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    View decor = a.getWindow().getDecorView();
    Uri uri = Uri.parse("content://media/external/video/9");
    DataSource ds = DataSource.toDataSource(a, uri);
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_DURATION, "24000");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH, "1080");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT, "1920");
    Bitmap b = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888);
    new Canvas(b).drawColor(Color.rgb(60, 120, 70));
    ShadowMediaMetadataRetriever.addFrame(ds, 0L, b);
    a.load(uri, null, null);
    long end = System.currentTimeMillis() + 6000;
    while (System.currentTimeMillis() < end && a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility() != View.VISIBLE) {
      Thread.sleep(50);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    java.lang.reflect.Method m = MainActivity.class.getDeclaredMethod("showPanel", int.class);
    m.setAccessible(true);
    m.invoke(a, 0);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(decor, "panel-trim-lane");
  }

  /** The sound-effect section of the audio panel: two placed effects, each one removable in a single tap. */
  @Test public void soundEffectSectionShowsWhatIsPlaced() throws Exception {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    View decor = a.getWindow().getDecorView();
    Uri uri = Uri.parse("content://media/external/video/9");
    DataSource ds = DataSource.toDataSource(a, uri);
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_DURATION, "24000");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH, "1080");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT, "1920");
    Bitmap b = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888);
    new Canvas(b).drawColor(Color.rgb(60, 120, 70));
    ShadowMediaMetadataRetriever.addFrame(ds, 0L, b);
    a.load(uri, null, null);
    long end = System.currentTimeMillis() + 6000;
    while (System.currentTimeMillis() < end && a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility() != View.VISIBLE) {
      Thread.sleep(50);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    java.lang.reflect.Method m = MainActivity.class.getDeclaredMethod("showPanel", int.class);
    m.setAccessible(true);
    m.invoke(a, 7);
    a.addSfxForTest("whoosh-fast-soft", 1200);
    a.addSfxForTest("pop-medium-in", 8400);
    java.lang.reflect.Method r = MainActivity.class.getDeclaredMethod("refreshSfxList");
    r.setAccessible(true);
    r.invoke(a);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    java.lang.reflect.Field cf = MainActivity.class.getDeclaredField("sfxCount");
    cf.setAccessible(true);
    android.widget.TextView cnt = (android.widget.TextView) cf.get(a);
    StringBuilder cps = new StringBuilder();
    for (char ch : cnt.getText().toString().toCharArray()) cps.append(String.format(java.util.Locale.US, "U+%04X ", (int) ch));
    System.out.println("SFXCOUNT text=[" + cnt.getText() + "] codepoints=" + cps);
    java.lang.reflect.Field pf = MainActivity.class.getDeclaredField("panelScroll");
    pf.setAccessible(true);
    android.widget.ScrollView ps = (android.widget.ScrollView) pf.get(a);
    java.lang.reflect.Field ff = MainActivity.class.getDeclaredField("sfxItems");
    ff.setAccessible(true);
    View items = (View) ff.get(a);
    View v = items;
    int top = 0;
    while (v != null && v != ps) { top += v.getTop(); v = (View) v.getParent(); }
    ps.scrollTo(0, Math.max(0, top - 40));
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(decor, "panel-sfx");
  }

  /** The narrow bar that broke run 53291913905 (312 px): the strip keeps at least half the width, so a drag
      lands on the strip instead of the margin, and the row names still have their column. */
  @Test @org.robolectric.annotation.Config(qualifiers = "w320dp-h480dp-mdpi")
  public void narrowBarKeepsTheStripDraggable() throws Exception {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    View decor = a.getWindow().getDecorView();
    Uri uri = Uri.parse("content://media/external/video/9");
    DataSource ds = DataSource.toDataSource(a, uri);
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_DURATION, "24000");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH, "1080");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT, "1920");
    Bitmap b = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888);
    new Canvas(b).drawColor(Color.rgb(60, 120, 70));
    ShadowMediaMetadataRetriever.addFrame(ds, 0L, b);
    a.load(uri, null, null);
    long end = System.currentTimeMillis() + 6000;
    while (System.currentTimeMillis() < end && a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility() != View.VISIBLE) {
      Thread.sleep(50);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    java.lang.reflect.Field bf = MainActivity.class.getDeclaredField("bar");
    bf.setAccessible(true);
    TrimBar bar = (TrimBar) bf.get(a);
    float w = bar.getWidth(), strip = bar.stripWidthForTest();
    System.out.println("NARROWBAR width=" + w + " strip=" + strip + " ratio=" + (strip / w));
    Assert.assertTrue("الشريط لازم يفضل نص العرض على الأقل: " + strip + " من " + w, w > 0 && strip >= w * 0.5f);
    shot(decor, "editor-narrow");
  }

  /** The bundled music library, as it appears in the audio panel. */
  @Test public void musicLibraryShowsInTheAudioPanel() throws Exception {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    View decor = a.getWindow().getDecorView();
    Uri uri = Uri.parse("content://media/external/video/9");
    DataSource ds = DataSource.toDataSource(a, uri);
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_DURATION, "24000");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH, "1080");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT, "1920");
    Bitmap b = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888);
    new Canvas(b).drawColor(Color.rgb(60, 120, 70));
    ShadowMediaMetadataRetriever.addFrame(ds, 0L, b);
    a.load(uri, null, null);
    long end = System.currentTimeMillis() + 6000;
    while (System.currentTimeMillis() < end && a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility() != View.VISIBLE) {
      Thread.sleep(50);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    java.lang.reflect.Method m = MainActivity.class.getDeclaredMethod("showPanel", int.class);
    m.setAccessible(true);
    m.invoke(a, 7);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    java.lang.reflect.Field pf = MainActivity.class.getDeclaredField("panelScroll");
    pf.setAccessible(true);
    android.widget.ScrollView ps = (android.widget.ScrollView) pf.get(a);
    View head = findByText(ps, "مكتبة موسيقى");
    Assert.assertNotNull("the music library is not in the audio panel", head);
    int top = 0;
    View v = head;
    while (v != null && v != ps) { top += v.getTop(); v = (View) v.getParent(); }
    ps.scrollTo(0, Math.max(0, top - 30));
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(decor, "panel-music");
  }

  private static View findByText(View root, String text) {
    if (root instanceof android.widget.TextView && text.contentEquals(((android.widget.TextView) root).getText())) return root;
    if (root instanceof android.view.ViewGroup) {
      android.view.ViewGroup g = (android.view.ViewGroup) root;
      for (int i = 0; i < g.getChildCount(); i++) {
        View hit = findByText(g.getChildAt(i), text);
        if (hit != null) return hit;
      }
    }
    return null;
  }

  /** The preview wearing the project's frame: the same clip shown at 16:9 and at 9:16. */
  @Test public void thePreviewWearsTheChosenFrame() throws Exception {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    View decor = a.getWindow().getDecorView();
    Uri uri = Uri.parse("content://media/external/video/9");
    DataSource ds = DataSource.toDataSource(a, uri);
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_DURATION, "24000");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH, "1080");
    ShadowMediaMetadataRetriever.addMetadata(ds, MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT, "1920");
    Bitmap b = Bitmap.createBitmap(480, 270, Bitmap.Config.ARGB_8888);
    new Canvas(b).drawColor(Color.rgb(60, 120, 70));
    ShadowMediaMetadataRetriever.addFrame(ds, 0L, b);
    a.load(uri, null, null);
    long end = System.currentTimeMillis() + 6000;
    while (System.currentTimeMillis() < end && a.findViewById(android.R.id.content).findViewWithTag("editor").getVisibility() != View.VISIBLE) {
      Thread.sleep(50);
      org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    a.setFrameShapeForTest(3, 0, 0);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(decor, "frame-16x9");
    a.setFrameShapeForTest(1, 0, 0);
    org.robolectric.shadows.ShadowLooper.idleMainLooper();
    shot(decor, "frame-9x16");
  }
}
