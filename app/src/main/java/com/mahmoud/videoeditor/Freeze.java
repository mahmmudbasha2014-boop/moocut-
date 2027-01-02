package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;

/**
 * A frozen frame: the picture that stands still for a while, while the rest of the project keeps its own
 * timing. The frame is written once as a JPEG and the export draws that file, so the held picture does not
 * depend on the decoder reaching the same frame again later.
 */
public final class Freeze {
  private Freeze(){}

  /** Writes the frame at atMs as a JPEG into dest and returns it, or null when the frame cannot be read. */
  public static File still(Context ctx, Uri video, long atMs, File dest) {
    MediaMetadataRetriever r = new MediaMetadataRetriever();
    try {
      r.setDataSource(ctx, video);
      Bitmap b = r.getFrameAtTime(Math.max(0, atMs) * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
      if (b == null) b = r.getFrameAtTime(Math.max(0, atMs) * 1000L, MediaMetadataRetriever.OPTION_CLOSEST);
      if (b == null) return null;
      FileOutputStream out = new FileOutputStream(dest);
      try {
        if (!b.compress(Bitmap.CompressFormat.JPEG, 92, out)) return null;
      } finally {
        out.close();
        b.recycle();
      }
      return dest;
    } catch (Exception e) {
      return null;
    } finally {
      try { r.release(); } catch (Exception ignored) { }
    }
  }
}
