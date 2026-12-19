package com.mahmoud.videoeditor;

import android.graphics.*;
import android.view.View;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

/** The narrowest common phone: anything that only fits on a wide screen is broken here. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, qualifiers = "w320dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TrimBarNarrowTest {
  @Test public void badgeAndLabelsFitOnANarrowScreen() throws Exception {
    TrimBar b = new TrimBar(RuntimeEnvironment.getApplication());
    int w = RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().widthPixels;
    System.out.println("NARROWWIDTH=" + w);
    long dur = 3600000;                       // an hour: the longest selection the badge can show
    b.setDuration(dur); b.setRange(0, dur - 1000); b.setPlayhead(0);
    b.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
    b.layout(0, 0, w, b.getMeasuredHeight());
    Bitmap bmp = Bitmap.createBitmap(w, b.getHeight(), Bitmap.Config.ARGB_8888);
    Canvas c = new Canvas(bmp); c.drawColor(0xff0f172a); b.draw(c);
    float d3 = RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
    int rightmost = -1;
    for (int y = (int) (1 * d3); y < (int) (17 * d3); y++) {
      for (int x = w - 1; x >= 0; x--) {
        int p = bmp.getPixel(x, y);
        if (((p >> 16) & 0xff) > 0xc0 && ((p >> 8) & 0xff) > 0xc0 && (p & 0xff) > 0xc0) { if (x > rightmost) rightmost = x; break; }
      }
    }
    Assert.assertTrue("badge text not found", rightmost > 0);
    System.out.println("NARROW width=" + w + " rightmost=" + rightmost + " margin=" + (w - 1 - rightmost) + " density=" + d3);
    Assert.assertTrue("badge text is closer than 16 px to the edge", w - 1 - rightmost >= 16);
    java.io.File dir = new java.io.File("/tmp/proj/visual"); dir.mkdirs();
    try (java.io.FileOutputStream f = new java.io.FileOutputStream("/tmp/proj/visual/trimbar-narrow.png")) { bmp.compress(Bitmap.CompressFormat.PNG, 100, f); }
  }
}
