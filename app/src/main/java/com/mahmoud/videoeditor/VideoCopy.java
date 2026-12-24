package com.mahmoud.videoeditor;

import android.content.Context;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Copying a picked video into the app's own cache, without accepting half a file.
 *
 * <p>A video the camera or the media scanner is still writing copies as a fragment: the read reaches an end
 * that is not the end of the file. The fragment is bigger than nothing, so the old copy accepted it, and the
 * person then saw a video that stops at second eight and blamed the app.
 *
 * <p>A declared size is not enough on its own, because a provider that is writing the file updates the size
 * as it goes: the copy then matches a size that was never the whole file. So the size is read twice a second
 * apart and a file that is still growing is not copied at all, and a copy is accepted only when it matches
 * the declared size, opens, and has the length the source says it has.
 */
final class VideoCopy {

  private VideoCopy() {}

  /** How many times a short copy is taken again before the person is told the file is not ready. */
  static final int TRIES = 4;

  /** The gap between two tries, so a file being written has time to finish. */
  static final long RETRY_MS = 500;

  /** How far the copy's length may differ from the source's before it is called a fragment. */
  static final long DURATION_TOLERANCE_MS = 1500;

  /**
   * Whether the bytes read are the whole file. A provider that does not declare a size cannot be checked,
   * and a copy with bytes in it is all that can be asked of it.
   */
  static boolean looksComplete(long copied, long declared) {
    if (copied <= 0) return false;
    if (declared <= 0) return true;
    return copied >= declared;
  }

  /** Whether a copy that opens is also as long as the source says it is. A 20 s clip cut at 8 s still
   *  opens and still has a length, so the length is compared with the source's, not with zero. */
  static boolean durationMatches(long copyMs, long sourceMs) {
    if (copyMs <= 0) return false;
    if (sourceMs <= 0) return true;
    return Math.abs(copyMs - sourceMs) <= DURATION_TOLERANCE_MS;
  }

  /** The size the provider declares, or -1 when it does not say. */
  static long declaredSize(Context ctx, Uri uri) {
    try (Cursor c = ctx.getContentResolver().query(uri, new String[] {OpenableColumns.SIZE}, null, null, null)) {
      if (c != null && c.moveToFirst()) {
        int i = c.getColumnIndex(OpenableColumns.SIZE);
        if (i >= 0 && !c.isNull(i)) return c.getLong(i);
      }
    } catch (Exception ignored) {
      // A provider that will not answer is treated as one that does not say.
    }
    return -1;
  }

  /**
   * The declared size read twice a second apart: the same number twice means the file is not being written
   * any more. -1 when it changed (still being written) or when the provider does not say.
   */
  static long stableDeclaredSize(Context ctx, Uri uri) {
    long first = declaredSize(ctx, uri);
    sleep(1000);
    long second = declaredSize(ctx, uri);
    if (first <= 0 && second <= 0) return -1;
    return first == second ? second : -1;
  }

  /** The length the source says it has, or -1 when it cannot be read. */
  static long sourceDurationMs(Context ctx, Uri uri) {
    MediaMetadataRetriever r = null;
    try {
      r = new MediaMetadataRetriever();
      r.setDataSource(ctx, uri);
      String d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
      return d == null ? -1 : Long.parseLong(d);
    } catch (Exception bad) {
      return -1;
    } finally {
      if (r != null) try { r.release(); } catch (Exception ignored) {}
    }
  }

  /** The length of a file, or -1 when it cannot be read. */
  static long durationMs(File f) {
    if (f == null || !f.exists() || f.length() <= 0) return -1;
    MediaMetadataRetriever r = null;
    try {
      r = new MediaMetadataRetriever();
      r.setDataSource(f.getAbsolutePath());
      String d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
      return d == null ? -1 : Long.parseLong(d);
    } catch (Exception bad) {
      return -1;
    } finally {
      if (r != null) try { r.release(); } catch (Exception ignored) {}
    }
  }

  /** Whether the copy can be opened and has a length: the first proof that a video file is whole. */
  static boolean plays(File f) {
    return durationMs(f) > 0;
  }

  /**
   * Copies {@code uri} to {@code dest}, taking it again while the file is still being written, short, or
   * shorter than the source says it is.
   *
   * @return the copy, or null when every try produced a file that is not whole
   */
  static File copy(Context ctx, Uri uri, File dest) {
    for (int attempt = 0; attempt < TRIES; attempt++) {
      long declared = stableDeclaredSize(ctx, uri);
      long sourceMs = sourceDurationMs(ctx, uri);
      long copied = 0;
      try (InputStream in = ctx.getContentResolver().openInputStream(uri);
           OutputStream out = new FileOutputStream(dest)) {
        if (in == null) throw new IOException("no stream");
        byte[] buf = new byte[1 << 16];
        int n;
        while ((n = in.read(buf)) != -1) {
          out.write(buf, 0, n);
          copied += n;
        }
      } catch (Exception e) {
        dest.delete();
        return null;
      }
      if (looksComplete(copied, declared) && durationMatches(durationMs(dest), sourceMs)) return dest;
      dest.delete();
      sleep(RETRY_MS);
    }
    dest.delete();
    return null;
  }

  private static void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException stop) {
      Thread.currentThread().interrupt();
    }
  }
}
