package com.mahmoud.videoeditor;

import android.content.Context;
import android.media.AudioFormat;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.net.Uri;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the clip's own audio track and measures how loud it is, window by window, so «حذف السكتات»
 * can find the pauses.
 *
 * <p>Only the per-window levels are kept while decoding: a ten minute clip costs a few thousand
 * floats, not a few hundred megabytes. The audio is resampled to 16 kHz mono on the way through,
 * which is plenty to tell a pause from speech.
 */
final class AudioScan {

  /** Sample rate the levels are measured at. */
  static final int RATE = 16000;

  /** Give up on a decode that runs longer than this. */
  private static final long TIMEOUT_NS = 180000000000L;

  private AudioScan() {}

  /** The cuts (source-time ms) in the clip's audio between startMs and endMs. */
  static List<long[]> cuts(Context context, Uri uri, long startMs, long endMs, int sensitivity)
      throws IOException {
    return SilenceCuts.cuts(levels(context, uri, startMs, endMs), startMs, sensitivity);
  }

  /** One dBFS value per {@link SilenceCuts#WINDOW_MS} window of [startMs,endMs]. */
  static float[] levels(Context context, Uri uri, long startMs, long endMs) throws IOException {
    if (endMs <= startMs) return new float[0];
    MediaExtractor ex = new MediaExtractor();
    MediaCodec codec = null;
    try {
      ex.setDataSource(context, uri, null);
      MediaFormat fmt = null;
      for (int i = 0; i < ex.getTrackCount(); i++) {
        MediaFormat f = ex.getTrackFormat(i);
        String mime = f.getString(MediaFormat.KEY_MIME);
        if (mime != null && mime.startsWith("audio/")) {
          fmt = f;
          ex.selectTrack(i);
          break;
        }
      }
      if (fmt == null) throw new IOException("المقطع مافيهوش صوت");
      int rate = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE);
      int channels = Math.max(1, fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT));
      int encoding = AudioFormat.ENCODING_PCM_16BIT;
      codec = MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME));
      codec.configure(fmt, null, null, 0);
      codec.start();
      ex.seekTo(startMs * 1000, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);

      int per = Math.max(1, RATE * SilenceCuts.WINDOW_MS / 1000);
      ArrayList<Float> out = new ArrayList<>();
      double sum = 0;
      int inWindow = 0;
      long taken = 0;
      long nextUs = startMs * 1000;
      boolean inputDone = false, done = false;
      long deadline = System.nanoTime() + TIMEOUT_NS;
      MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
      while (!done) {
        if (Thread.currentThread().isInterrupted() || System.nanoTime() > deadline) {
          throw new IOException("قراءة الصوت خدت وقت أطول من اللازم");
        }
        if (!inputDone) {
          int i = codec.dequeueInputBuffer(10000);
          if (i >= 0) {
            ByteBuffer b = codec.getInputBuffer(i);
            int n = ex.readSampleData(b, 0);
            long t = ex.getSampleTime();
            if (n < 0 || t > endMs * 1000) {
              codec.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
              inputDone = true;
            } else {
              codec.queueInputBuffer(i, 0, n, t, 0);
              ex.advance();
            }
          }
        }
        int o = codec.dequeueOutputBuffer(info, 10000);
        if (o == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
          MediaFormat f = codec.getOutputFormat();
          rate = f.getInteger(MediaFormat.KEY_SAMPLE_RATE);
          channels = Math.max(1, f.getInteger(MediaFormat.KEY_CHANNEL_COUNT));
          if (f.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
            encoding = f.getInteger(MediaFormat.KEY_PCM_ENCODING);
          }
          if (encoding != AudioFormat.ENCODING_PCM_16BIT
              && encoding != AudioFormat.ENCODING_PCM_FLOAT) {
            throw new IOException("صيغة الصوت مش مدعومة");
          }
        } else if (o >= 0) {
          ByteBuffer b = codec.getOutputBuffer(o).order(ByteOrder.LITTLE_ENDIAN);
          b.position(info.offset);
          b.limit(info.offset + info.size);
          int bytes = encoding == AudioFormat.ENCODING_PCM_FLOAT ? 4 : 2;
          int frames = info.size / (bytes * channels);
          for (int frame = 0; frame < frames; frame++) {
            float value = 0;
            for (int c = 0; c < channels; c++) {
              value += bytes == 4 ? b.getFloat() : b.getShort() / 32768f;
            }
            value /= channels;
            long t = info.presentationTimeUs + frame * 1000000L / Math.max(1, rate);
            while (t >= nextUs && nextUs < endMs * 1000) {
              sum += value * value;
              inWindow++;
              taken++;
              nextUs = startMs * 1000 + taken * 1000000L / RATE;
              if (inWindow >= per) {
                out.add(db(sum, per));
                sum = 0;
                inWindow = 0;
              }
            }
          }
          done = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
          codec.releaseOutputBuffer(o, false);
        }
      }
      float[] arr = new float[out.size()];
      for (int i = 0; i < arr.length; i++) arr[i] = out.get(i);
      return arr;
    } catch (RuntimeException e) {
      throw new IOException(e.getMessage() == null ? "مقدرتش أقرا الصوت" : e.getMessage());
    } finally {
      if (codec != null) {
        try {
          codec.stop();
        } catch (Exception ignored) {
        }
        codec.release();
      }
      ex.release();
    }
  }

  /** RMS of these samples in dBFS; the same scale {@link SilenceCuts#levels} uses. */
  static float db(double sumSquares, int count) {
    if (count <= 0) return -100f;
    double rms = Math.sqrt(sumSquares / count);
    return rms <= 1e-7 ? -100f : (float) (20 * Math.log10(rms));
  }
}
