package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;

/**
 * Reversing a clip: which moments of the source to read, in which order to play them back, and when the
 * clip is too long to do it this way.
 *
 * <p>The editor's export library has no reverse, so the picture is rebuilt from frames: one still per frame,
 * played back last first. That costs a frame grab each, so it is honest about its limit instead of running
 * for minutes without saying anything.
 */
public final class Reverse {
  private Reverse() { }

  /**
   * The longest clip that can be reversed this way. One number, one place — the words in the refusal are
   * built from it, so the message can never promise a length the code does not do.
   *
   * <p>Measured on the API 33 emulator (run 53277651302): 196 ms per frame, so 10 s at 30 fps is 300 frames
   * and about a minute of grabbing. A faster phone will do better; a slower one is why this stays the number
   * the measurement supports and not the one that sounds nice.
   */
  public static final long MAX_MS = 10000;

  /** Seconds in the limit, for the words shown to the person. */
  public static long maxSeconds() { return MAX_MS / 1000; }

  /** Said in the editor before a reversed clip is made. The picture turns round; the sound does not. */
  public static final String MUTED_NOTE = "العكس بيقلب الصورة بس — الصوت مش معكوس في النسخة دي";

  /** Why this clip cannot be reversed here, or null when it can. The words are shown to the person. */
  public static String refusal(long lengthMs, float fps) {
    if (lengthMs <= 0) return "المقطع فاضي.";
    if (fps <= 0f) return "مش قادر أقرا معدل فريمات المقطع ده.";
    if (lengthMs > MAX_MS) {
      /* A refusal that leaves the person standing is not a refusal, it is a dead end: the way out goes in
         the same sentence. */
      return "العكس للـ" + maxSeconds() + " ثانية الأولى — قسّم المقطع وجرّب جزء جزء (المقطع ده "
          + Math.round(lengthMs / 1000.0) + " ثانية).";
    }
    return null;
  }

  /** How many frames the clip takes at this rate, or 0 when it cannot be reversed here. */
  public static int frameCount(long lengthMs, float fps) {
    if (refusal(lengthMs, fps) != null) return 0;
    return Math.max(1, Math.round(lengthMs * fps / 1000f));
  }

  /** The moments to read, in source order: one per frame, starting at fromMs. */
  public static long[] frameTimes(long fromMs, long toMs, float fps) {
    int n = frameCount(toMs - fromMs, fps);
    if (n == 0) return null;
    long[] t = new long[n];
    for (int i = 0; i < n; i++) t[i] = fromMs + Math.round(i * 1000.0 / fps);
    return t;
  }

  /**
   * Writes one JPEG per moment into dir, in the order given. Null when a frame cannot be read, so the caller
   * never builds a reversed clip out of a hole.
   */
  public static File[] grab(Context ctx, Uri video, long[] times, File dir) {
    if (times == null || times.length == 0) return null;
    MediaMetadataRetriever r = new MediaMetadataRetriever();
    try {
      r.setDataSource(ctx, video);
      File[] out = new File[times.length];
      for (int i = 0; i < times.length; i++) {
        Bitmap b = r.getFrameAtTime(Math.max(0, times[i]) * 1000L, MediaMetadataRetriever.OPTION_CLOSEST);
        if (b == null) b = r.getFrameAtTime(Math.max(0, times[i]) * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
        if (b == null) return null;
        File f = new File(dir, "rev-" + i + ".jpg");
        FileOutputStream o = new FileOutputStream(f);
        try {
          if (!b.compress(Bitmap.CompressFormat.JPEG, 92, o)) return null;
        } finally {
          o.close();
          b.recycle();
        }
        out[i] = f;
      }
      return out;
    } catch (Exception e) {
      return null;
    } finally {
      try { r.release(); } catch (Exception ignored) { }
    }
  }

  /** The same moments in the order they play back: the last frame first. */
  public static long[] playbackOrder(long[] sourceOrder) {
    if (sourceOrder == null) return null;
    long[] r = new long[sourceOrder.length];
    for (int i = 0; i < sourceOrder.length; i++) r[i] = sourceOrder[sourceOrder.length - 1 - i];
    return r;
  }
}
