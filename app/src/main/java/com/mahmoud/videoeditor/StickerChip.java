package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

/** A tappable preview of one sticker shape, drawn at whatever size the row gives it. */
public class StickerChip extends View {

  private final int shape, color;

  public StickerChip(Context c, int shape, int color) {
    super(c);
    this.shape = shape;
    this.color = color;
    setContentDescription("ملصق " + StickerShape.NAMES[Math.max(0, Math.min(StickerShape.NAMES.length - 1, shape))]);
  }

  @Override protected void onDraw(Canvas c) {
    float r = Math.min(getWidth(), getHeight()) / 2f * 0.68f;
    StickerShape.draw(c, shape, getWidth() / 2f, getHeight() / 2f, r, color);
  }
}
