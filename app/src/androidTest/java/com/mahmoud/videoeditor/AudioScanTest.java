package com.mahmoud.videoeditor;

import android.content.Context;
import android.net.Uri;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.*;
import java.util.List;
import org.junit.*;
import org.junit.runner.RunWith;

/** «حذف السكتات» must read a real audio track on the device and never return nonsense. */
@RunWith(AndroidJUnit4.class)
public class AudioScanTest {

  private File stage(String name) throws IOException {
    Context test = InstrumentationRegistry.getInstrumentation().getContext();
    Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    File out = new File(app.getCacheDir(), name);
    try (InputStream in = test.getAssets().open(name);
        OutputStream o = new FileOutputStream(out)) {
      byte[] b = new byte[65536];
      int n;
      while ((n = in.read(b)) > 0) o.write(b, 0, n);
    }
    return out;
  }

  @Test public void readsLevelsFromARealAudioTrack() throws Exception {
    Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    Uri uri = Uri.fromFile(stage("music.m4a"));
    float[] levels = AudioScan.levels(app, uri, 0, 3000);
    Assert.assertTrue("no windows measured", levels.length > 50);
    Assert.assertTrue("expected about 150 windows for 3 s", levels.length <= 160);
    for (float v : levels) {
      Assert.assertFalse("level is NaN", Float.isNaN(v));
      Assert.assertTrue("level above full scale: " + v, v <= 0.5f);
      Assert.assertTrue("level below the floor: " + v, v >= -100.5f);
    }
  }

  @Test public void everySensitivityReturnsCutsInsideTheRange() throws Exception {
    Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    Uri uri = Uri.fromFile(stage("h264_aac.mp4"));
    for (int sens = 0; sens < SilenceCuts.THRESHOLDS_DB.length; sens++) {
      List<long[]> cuts = AudioScan.cuts(app, uri, 0, 4000, sens);
      for (long[] c : cuts) {
        Assert.assertTrue("cut starts before the clip: " + c[0], c[0] >= 0);
        Assert.assertTrue("cut ends after the clip: " + c[1], c[1] <= 4000);
        Assert.assertTrue("cut is too short: " + (c[1] - c[0]), c[1] - c[0] >= SilenceCuts.MIN_CUT_MS);
      }
    }
  }

  @Test public void aClipWithoutAudioSaysSo() throws Exception {
    Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    Uri uri = Uri.fromFile(stage("portrait_noaudio.mp4"));
    try {
      AudioScan.levels(app, uri, 0, 1000);
      Assert.fail("a clip with no audio track should throw");
    } catch (IOException expected) {
      Assert.assertTrue("message should say there is no sound",
          expected.getMessage() != null && expected.getMessage().contains("صوت"));
    }
  }
}
