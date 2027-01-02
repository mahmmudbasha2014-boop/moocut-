package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.TextureView;
import android.widget.FrameLayout;

import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.common.VideoSize;
import androidx.media3.exoplayer.ExoPlayer;

/**
 * Preview player drawn in the normal view tree (TextureView), so screen recorders and overlays always see the
 * frames. Same small API as VideoView.
 *
 * The engine is ExoPlayer, not MediaPlayer. On the emulator image the platform player cannot open a data source
 * at all (`setDataSource failed: status=0x80000000`) while ExoPlayer's MediaCodec path with a software fallback
 * decodes the same file - measured on matube, 28 Dec 2026: a 6 s clip played to 0:06/0:06 with
 * c2.goldfish.h264.decoder doing the work. A preview that cannot open the file is not a preview.
 */
public class TexVideo extends FrameLayout implements TextureView.SurfaceTextureListener {
  private final TextureView tv;
  private ExoPlayer exo;
  private Uri uri;
  private boolean prepared, pendingStart;
  private int pendingSeek = 0, vw = 0, vh = 0;
  private float vol = 1f;
  private float playSpeed = 1f;
  private boolean matrixSet;
  private final Handler main = new Handler(Looper.getMainLooper());

  /** Called on the main thread once the file is ready to show. */
  public Runnable onPrepared;
  /** Called on the main thread when the file cannot be opened or decoded. */
  public Runnable onError;
  public Runnable onSize;

  public TexVideo(Context c) {
    super(c);
    tv = new TextureView(c);
    tv.setSurfaceTextureListener(this);
    addView(tv, new LayoutParams(-1, -1, Gravity.CENTER));
  }

  public boolean hasColorMatrixForTest() { return matrixSet; }

  public void setColorMatrix(float[] m) {
    matrixSet = m != null;
    if (m == null) { tv.setLayerType(LAYER_TYPE_NONE, null); return; }
    android.graphics.Paint pt = new android.graphics.Paint();
    pt.setColorFilter(new android.graphics.ColorMatrixColorFilter(new android.graphics.ColorMatrix(m)));
    tv.setLayerType(LAYER_TYPE_HARDWARE, pt);
  }

  public int videoW() { return vw; }
  public int videoH() { return vh; }

  /** Preview volume, 0 to 1. Set before or after the file is opened. */
  /** Plays at the project's speed, so the preview runs at the pace the export will. */
  public void setSpeed(float speed) {
    playSpeed = Math.max(0.1f, Math.min(4f, speed));
    if (exo != null) exo.setPlaybackParameters(new PlaybackParameters(playSpeed));
  }

  public float speed() { return playSpeed; }

  public void setVolume(float v) {
    vol = Math.max(0f, Math.min(1f, v));
    if (exo != null) { try { exo.setVolume(vol); } catch (Exception ignored) { } }
  }

  public void setVideoURI(Uri u) {
    uri = u; vw = 0; vh = 0; pendingStart = false; pendingSeek = 0;
    open();
  }

  private void open() {
    release();
    if (uri == null || !tv.isAvailable()) return;
    try {
      ExoPlayer p = new ExoPlayer.Builder(getContext()).build();
      exo = p;
      p.setVideoTextureView(tv);
      p.setVolume(vol);
      p.setPlaybackParameters(new PlaybackParameters(playSpeed));
      p.addListener(new Player.Listener() {
        @Override public void onVideoSizeChanged(VideoSize s) {
          vw = s.width; vh = s.height;
          fit();
          if (onSize != null) onSize.run();
        }

        @Override public void onPlaybackStateChanged(int state) {
          if (state == Player.STATE_READY) {
            prepared = true;
            android.util.Size v = null;
            try { v = new android.util.Size(p.getVideoSize().width, p.getVideoSize().height); } catch (Exception ignored) { }
            if (v != null && v.getWidth() > 0) { vw = v.getWidth(); vh = v.getHeight(); }
            fit();
            if (onSize != null) onSize.run();
            if (pendingSeek > 0) { p.seekTo(pendingSeek); }
            if (onPrepared != null) onPrepared.run();
            if (pendingStart) { pendingStart = false; p.play(); }
          }
        }

        @Override public void onPlayerError(PlaybackException e) {
          prepared = false;
          android.util.Log.e("moocut", "preview: cannot play " + uri + " -> " + e);
          if (onError != null) onError.run();
        }
      });
      p.setMediaItem(MediaItem.fromUri(uri));
      p.prepare();
    } catch (Exception e) {
      prepared = false;
      android.util.Log.e("moocut", "preview: cannot open " + uri + " -> " + e);
      if (onError != null) onError.run();
    }
  }

  private void release() {
    prepared = false;
    if (exo != null) { try { exo.release(); } catch (Exception ignored) { } exo = null; }
  }

  public void seekTo(int ms) {
    pendingSeek = ms;
    if (prepared && exo != null) { try { exo.seekTo(ms); } catch (Exception ignored) { } }
  }

  public int getCurrentPosition() {
    if (prepared && exo != null) { try { return (int) exo.getCurrentPosition(); } catch (Exception ignored) { } }
    return pendingSeek;
  }

  public boolean isPlaying() {
    try { return prepared && exo != null && exo.isPlaying(); } catch (Exception e) { return false; }
  }

  public void start() {
    if (prepared && exo != null) { try { exo.play(); } catch (Exception ignored) { } } else pendingStart = true;
  }

  public void pause() {
    pendingStart = false;
    if (prepared && exo != null) { try { exo.pause(); } catch (Exception ignored) { } }
  }

  public void stopPlayback() { pendingStart = false; release(); }

  /* ==================================================================================================
     UNVERIFIED — the player's canvas and its rotation matrix.
     This is written but NOT called by anything yet, on purpose. The arithmetic it uses (FrameFit) is measured
     on the host, but the TextureView transform below cannot be checked without a device, and every emulator
     run on 26 Dec died before a test started. A matrix like this that is only reasoned about is exactly the
     "green unit, wrong picture on the phone" case: it stays unwired and marked until a frame is seen.
     What it will do once wired: lay the player out in the export's canvas box (the aspect the person picked,
     the turn they picked), and transform the texture so the frame is turned and cropped or fitted inside that
     box instead of being letterboxed at its own aspect.
     ================================================================================================== */
  private int canvasDeg, canvasAspectSet;
  private float canvasAspect;
  private boolean canvasCrop;

  /** UNVERIFIED, not wired: the box and the turn the player should draw in. */
  /** What the preview canvas is showing, so a test can read it instead of trusting a picture. */
  public float canvasAspectForTest() { return canvasAspectSet == 1 ? canvasAspect : 0f; }
  public int canvasDegreesForTest() { return canvasDeg; }

  public void setCanvas(int degrees, float aspect, boolean crop) {
    canvasDeg = ((degrees % 360) + 360) % 360;
    canvasAspect = aspect;
    canvasAspectSet = 1;
    canvasCrop = crop;
    fit();
  }

  /** UNVERIFIED, not wired: the transform that turns the frame inside the canvas box and crops or fits it. */
  private void applyCanvasTransform(int cw, int ch) {
    if (canvasAspectSet == 0 || vw <= 0 || vh <= 0 || cw <= 0 || ch <= 0) return;
    int[] r = FrameFit.rotated(vw, vh, canvasDeg);
    float[] place = FrameFit.placement(r[0], r[1], cw, ch, canvasCrop);
    float s = place[6] / (float) r[0];
    android.graphics.Matrix m = new android.graphics.Matrix();
    // undo the stretch the view applies to the content, then turn it and scale it about the box's middle
    m.setScale(vw / (float) cw, vh / (float) ch);
    android.graphics.Matrix scale = new android.graphics.Matrix();
    scale.setScale(s, s, cw / 2f, ch / 2f);
    android.graphics.Matrix turn = new android.graphics.Matrix();
    turn.setRotate(canvasDeg, cw / 2f, ch / 2f);
    m.postConcat(scale);
    m.postConcat(turn);
    tv.setTransform(m);
  }

  @Override protected void onSizeChanged(int w, int h, int ow, int oh) { super.onSizeChanged(w, h, ow, oh); fit(); }

  private void fit() {
    int W = getWidth(), H = getHeight();
    if (W <= 0 || H <= 0) return;
    /* With a frame shape chosen the box is that shape, not the source's: a 16:9 project shows a 16:9 box with
       the picture placed inside it, which is what the export writes. Without one it is the source's shape. */
    float ar = canvasAspectSet == 1 && canvasAspect > 0 ? canvasAspect
        : (vw > 0 && vh > 0 ? vw / (float) vh : 0f);
    if (ar <= 0) return;
    int nw, nh;
    if (W / (float) H > ar) { nh = H; nw = Math.round(H * ar); } else { nw = W; nh = Math.round(W / ar); }
    LayoutParams lp = (LayoutParams) tv.getLayoutParams();
    if (lp.width != nw || lp.height != nh) { lp.width = nw; lp.height = nh; lp.gravity = Gravity.CENTER; tv.setLayoutParams(lp); }
    applyCanvasTransform(nw, nh);
  }

  @Override public void onSurfaceTextureAvailable(SurfaceTexture st, int w, int h) {
    int pos = pendingSeek;
    open();
    pendingSeek = pos;
  }
  @Override public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w, int h) { }
  @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture st) {
    pendingSeek = getCurrentPosition(); pendingStart = false;
    release();
    return true;
  }
  @Override public void onSurfaceTextureUpdated(SurfaceTexture st) { }
}
