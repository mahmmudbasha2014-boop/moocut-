package com.mahmoud.videoeditor;

import java.io.File;

/**
 * Reads a finished export's own length, the number the export gate compares against what was selected.
 * It throws instead of returning a guess: a read that failed must reach the gate as a failure, so the
 * gate refuses the file rather than letting an unchecked file through.
 */
final class ExportDuration {
  private ExportDuration() {}

  static long read(File f) throws Exception {
    if (f == null || !f.isFile()) throw new java.io.IOException("no file");
    android.media.MediaMetadataRetriever mr = new android.media.MediaMetadataRetriever();
    try {
      mr.setDataSource(f.getAbsolutePath());
      String v = mr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
      if (v == null) throw new java.io.IOException("no duration in metadata");
      long d = Long.parseLong(v);
      if (d <= 0) throw new java.io.IOException("duration " + d);
      return d;
    } finally {
      try { mr.release(); } catch (Exception ignored) { }
    }
  }
}
