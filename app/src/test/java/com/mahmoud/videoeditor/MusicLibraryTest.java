package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/** Every bundled track is really in the APK, really readable, and really recorded in the licence file. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public class MusicLibraryTest {

  private static String read(InputStream in) throws Exception {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    byte[] buf = new byte[8192];
    int n;
    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
    return new String(out.toByteArray(), "UTF-8");
  }

  @Test public void everyTrackIsInTheApkAndInTheLicenceRecord() throws Exception {
    Context c = RuntimeEnvironment.getApplication();
    String record;
    try (InputStream in = c.getAssets().open("licenses/music-freepd.txt")) { record = read(in); }
    assertEquals("the library has six tracks", 6, MusicLibrary.NAMES.length);
    for (String name : MusicLibrary.NAMES) {
      byte[] head = new byte[64];
      int got;
      try (InputStream in = c.getAssets().open("music/" + name + ".ogg")) { got = in.read(head); }
      assertTrue(name + " is empty", got > 4);
      assertEquals(name + " is not an Ogg file", "OggS", new String(head, 0, 4, "US-ASCII"));
      assertTrue("no licence line for " + name, record.contains(name + ".ogg"));
    }
    assertTrue("the record does not name CC0", record.contains("CC0"));
  }

  @Test public void pickingATrackSetsTheProjectMusic() {
    MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
    a.useLibraryMusic("be-chillin");
    assertNotNull("no music set", a.music);
    assertEquals(MusicLibrary.label("be-chillin"), a.musicName);
    assertTrue("the music is not a local file", a.music.toString().startsWith("file:"));
  }
}
