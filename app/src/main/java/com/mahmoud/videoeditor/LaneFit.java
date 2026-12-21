package com.mahmoud.videoeditor;

/**
 * How a lane clip is fitted onto the project canvas before it is composited.
 *
 * <p>Without this the compositor draws the clip at its own size on the canvas and fills the rest with
 * black bars. A video editor covers the canvas: the clip is scaled until both sides reach the edge and
 * what spills over is cropped from the middle. Contain is the other choice, not the default.
 */
final class LaneFit {
  private LaneFit(){}

  /** Fill the canvas and crop the overflow, centred. The default. */
  static final int COVER = 0;
  /** Show the whole clip; the canvas colour shows around it. */
  static final int CONTAIN = 1;

  static float coverScale(long canvasW,long canvasH,long srcW,long srcH){
    if(srcW<=0||srcH<=0||canvasW<=0||canvasH<=0)return 1f;
    return Math.max(canvasW/(float)srcW,canvasH/(float)srcH);
  }

  static float containScale(long canvasW,long canvasH,long srcW,long srcH){
    if(srcW<=0||srcH<=0||canvasW<=0||canvasH<=0)return 1f;
    return Math.min(canvasW/(float)srcW,canvasH/(float)srcH);
  }

  /** Cover crops when one side of the scaled clip runs past the canvas. */
  static boolean cropsOnCover(long canvasW,long canvasH,long srcW,long srcH){
    float s=coverScale(canvasW,canvasH,srcW,srcH);
    return s*srcW>canvasW+0.5f||s*srcH>canvasH+0.5f;
  }

  /** The media3 layout that goes with a mode: cover crops to the canvas aspect, contain fits inside. */
  static int layoutFor(int mode){
    return mode==CONTAIN
      ? androidx.media3.effect.Presentation.LAYOUT_SCALE_TO_FIT
      : androidx.media3.effect.Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP;
  }
}
