package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.widget.FrameLayout;

/** Preview player drawn in the normal view tree (TextureView), so screen recorders and overlays always see the frames. Same small API as VideoView. */
public class TexVideo extends FrameLayout implements TextureView.SurfaceTextureListener {
  private final TextureView tv;
  private MediaPlayer mp;
  private Surface surface;
  private Uri uri;
  private boolean prepared, pendingStart;
  private int pendingSeek = 0, vw = 0, vh = 0;
  private float vol = 1f;
  private MediaPlayer.OnErrorListener errorListener;
  private MediaPlayer.OnPreparedListener preparedListener;

  public TexVideo(Context c) {
    super(c);
    tv = new TextureView(c);
    tv.setSurfaceTextureListener(this);
    addView(tv, new LayoutParams(-1, -1, Gravity.CENTER));
  }

  public void setColorMatrix(float[] m) {
    if (m == null) { tv.setLayerType(LAYER_TYPE_NONE, null); return; }
    android.graphics.Paint pt = new android.graphics.Paint();
    pt.setColorFilter(new android.graphics.ColorMatrixColorFilter(new android.graphics.ColorMatrix(m)));
    tv.setLayerType(LAYER_TYPE_HARDWARE, pt);
  }
  public int videoW(){return vw;}
  public int videoH(){return vh;}
  public Runnable onSize;
  public void setOnErrorListener(MediaPlayer.OnErrorListener l) { errorListener = l; }
  public void setOnPreparedListener(MediaPlayer.OnPreparedListener l) { preparedListener = l; }

  /** Preview volume, 0 to 1. Set before or after the file is opened. */
  public void setVolume(float v) {
    vol = Math.max(0f, Math.min(1f, v));
    if (mp != null) { try { mp.setVolume(vol, vol); } catch (Exception ignored) {} }
  }

  public void setVideoURI(Uri u) {
    uri = u; vw = 0; vh = 0; pendingStart = false; pendingSeek = 0;
    open();
  }

  private void open() {
    release();
    if (uri == null || surface == null) return;
    try {
      MediaPlayer m = new MediaPlayer();
      mp = m;
      m.setDataSource(getContext(), uri);
      m.setVolume(vol, vol);
      m.setSurface(surface);
      m.setOnVideoSizeChangedListener((p, w, h) -> { vw = w; vh = h; fit(); if(onSize!=null)onSize.run(); });
      m.setOnPreparedListener(p -> {
        prepared = true;
        vw = p.getVideoWidth(); vh = p.getVideoHeight(); fit(); if(onSize!=null)onSize.run();
        if (pendingSeek > 0) seekNow(pendingSeek);
        if (preparedListener != null) preparedListener.onPrepared(p);
        if (pendingStart) { pendingStart = false; p.start(); }
      });
      m.setOnErrorListener((p, w, x) -> {
        prepared = false;
        return errorListener != null && errorListener.onError(p, w, x);
      });
      m.prepareAsync();
    } catch (Exception e) {
      prepared = false;
      if (errorListener != null) errorListener.onError(null, 1, 0);
    }
  }

  private void release() {
    prepared = false;
    if (mp != null) { try { mp.release(); } catch (Exception ignored) { } mp = null; }
  }

  private void seekNow(int ms) {
    if (Build.VERSION.SDK_INT >= 26) mp.seekTo(ms, MediaPlayer.SEEK_CLOSEST); else mp.seekTo(ms);
  }

  public void seekTo(int ms) {
    pendingSeek = ms;
    if (prepared && mp != null) { try { seekNow(ms); } catch (Exception ignored) { } }
  }

  public int getCurrentPosition() {
    if (prepared && mp != null) { try { return mp.getCurrentPosition(); } catch (Exception ignored) { } }
    return pendingSeek;
  }

  public boolean isPlaying() {
    try { return prepared && mp != null && mp.isPlaying(); } catch (Exception e) { return false; }
  }

  public void start() {
    if (prepared && mp != null) { try { mp.start(); } catch (Exception ignored) { } } else pendingStart = true;
  }

  public void pause() {
    pendingStart = false;
    if (prepared && mp != null) { try { if (mp.isPlaying()) mp.pause(); } catch (Exception ignored) { } }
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
    if (W <= 0 || H <= 0 || vw <= 0 || vh <= 0) return;
    float s = Math.min((float) W / vw, (float) H / vh);
    LayoutParams lp = (LayoutParams) tv.getLayoutParams();
    int nw = Math.round(vw * s), nh = Math.round(vh * s);
    if (lp.width != nw || lp.height != nh) { lp.width = nw; lp.height = nh; lp.gravity = Gravity.CENTER; tv.setLayoutParams(lp); }
  }

  @Override public void onSurfaceTextureAvailable(SurfaceTexture st, int w, int h) {
    surface = new Surface(st);
    int pos = pendingSeek;
    open();
    pendingSeek = pos;
  }
  @Override public void onSurfaceTextureSizeChanged(SurfaceTexture st, int w, int h) { }
  @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture st) {
    pendingSeek = getCurrentPosition(); pendingStart = false;
    release();
    if (surface != null) { surface.release(); surface = null; }
    return true;
  }
  @Override public void onSurfaceTextureUpdated(SurfaceTexture st) { }
}
