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
 * person then saw a video that stops at second eight and blamed the app. The copy is only accepted when it
 * matches the size the provider declares and can be opened; otherwise it is taken again, and a copy that
 * stays short is refused with a message that says so.
 */
final class VideoCopy {

  private VideoCopy() {}

  /** How many times a short copy is taken again before the person is told the file is not ready. */
  static final int TRIES = 4;

  /**
   * Whether the bytes read are the whole file. A provider that does not declare a size cannot be checked,
   * and a copy with bytes in it is all that can be asked of it.
   */
  static boolean looksComplete(long copied, long declared) {
    if (copied <= 0) return false;
    if (declared <= 0) return true;
    return copied >= declared;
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

  /** Whether the copy can be opened and has a length: the only proof that a video file is whole. */
  static boolean plays(File f) {
    if (f == null || !f.exists() || f.length() <= 0) return false;
    MediaMetadataRetriever r = null;
    try {
      r = new MediaMetadataRetriever();
      r.setDataSource(f.getAbsolutePath());
      String d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
      return d != null && Long.parseLong(d) > 0;
    } catch (Exception bad) {
      return false;
    } finally {
      if (r != null) try { r.release(); } catch (Exception ignored) {}
    }
  }

  /**
   * Copies {@code uri} to {@code dest}, taking it again while the copy is short or unreadable.
   *
   * @return the copy, or null when every try produced a file that is not whole
   */
  static File copy(Context ctx, Uri uri, File dest) {
    long declared = declaredSize(ctx, uri);
    for (int attempt = 0; attempt < TRIES; attempt++) {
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
      if (looksComplete(copied, declared) && plays(dest)) return dest;
      dest.delete();
      try {
        Thread.sleep(700);
      } catch (InterruptedException stop) {
        Thread.currentThread().interrupt();
        return null;
      }
    }
    dest.delete();
    return null;
  }
}
