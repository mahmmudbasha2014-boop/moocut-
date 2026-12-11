package com.mahmoud.videoeditor;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns raw speech-to-text lines into captions that fit on screen.
 *
 * <p>One line from the recognizer can be a whole sentence: drawn as one caption it shrinks until it
 * is unreadable. A long line is cut at word boundaries into chunks of at most {@link #MAX_CHARS}
 * characters, preferring to cut after punctuation, and the cue's time is divided by how much of the
 * line each chunk covers. A chunk too short to read takes a little of the silence after it.
 *
 * <p>Pure Java with no Android calls, so it is unit tested on the host.
 */
final class CaptionCues {

  /** Longest text we keep in one caption before splitting it. */
  static final int MAX_CHARS = 40;

  /** Shortest cue we let through: below this the caption flashes. */
  static final long MIN_MS = 700;

  private CaptionCues() {}

  static List<CaptionOverlay.Cue> tidy(List<CaptionOverlay.Cue> raw) {
    List<CaptionOverlay.Cue> out = new ArrayList<>();
    if (raw == null) return out;
    for (CaptionOverlay.Cue c : raw) {
      if (c == null || c.endMs <= c.startMs) continue;
      String text = clean(c.text);
      if (text.isEmpty()) continue;
      List<String> parts = split(text);
      if (parts.size() == 1) {
        out.add(new CaptionOverlay.Cue(c.startMs, c.endMs, parts.get(0)));
        continue;
      }
      int total = 0;
      for (String p : parts) total += p.length();
      long t = c.startMs;
      for (int i = 0; i < parts.size(); i++) {
        String p = parts.get(i);
        long end = i == parts.size() - 1 ? c.endMs : t + Math.round((c.endMs - c.startMs) * (double) p.length() / total);
        if (end <= t) end = Math.min(c.endMs, t + 120);
        out.add(new CaptionOverlay.Cue(t, end, p));
        t = end;
      }
    }
    stretchShortCues(out);
    return out;
  }

  /** Trim, drop bidi/zero-width marks that would show as empty boxes, and collapse runs of spaces. */
  static String clean(String text) {
    if (text == null) return "";
    StringBuilder sb = new StringBuilder(text.length());
    boolean space = false;
    for (int i = 0; i < text.length(); i++) {
      char ch = text.charAt(i);
      if (ch == '\u200b' || ch == '\u200c' || ch == '\u200d' || ch == '\u200e' || ch == '\u200f'
          || ch == '\ufeff' || ch == '\u00ad') continue;
      if (Character.isWhitespace(ch)) { space = true; continue; }
      if (space && sb.length() > 0) sb.append(' ');
      space = false;
      sb.append(ch);
    }
    return sb.toString().trim();
  }

  /** Cut a line into readable chunks at word boundaries. */
  static List<String> split(String text) {
    List<String> parts = new ArrayList<>();
    String rest = clean(text);
    while (rest.length() > MAX_CHARS) {
      int cut = bestCut(rest);
      parts.add(rest.substring(0, cut).trim());
      rest = rest.substring(cut).trim();
    }
    if (!rest.isEmpty()) parts.add(rest);
    return parts;
  }

  /**
   * Where to cut a line that is longer than MAX_CHARS: the last word break inside the window, or
   * sooner if a chunk ends on punctuation and is already reasonably long.
   */
  private static int bestCut(String text) {
    int window = Math.min(text.length() - 1, MAX_CHARS);
    int floor = Math.max(1, window / 2);
    for (int i = window; i > floor; i--) {
      char ch = text.charAt(i - 1);
      if (isPunctuation(ch) && i >= MAX_CHARS / 3) return i;
    }
    for (int i = window; i > 0; i--) if (text.charAt(i - 1) == ' ') return i - 1;
    // One very long word: cut where the window ends rather than keep growing.
    return window;
  }

  private static boolean isPunctuation(char ch) {
    return ch == '.' || ch == '!' || ch == '?' || ch == '\u061f' || ch == '\u060c' || ch == '\u061b'
        || ch == ':' || ch == '\u06d4';
  }

  /** Give a cue that is too short a little of the silence after it, without overlapping the next one. */
  private static void stretchShortCues(List<CaptionOverlay.Cue> cues) {
    for (int i = 0; i < cues.size(); i++) {
      CaptionOverlay.Cue c = cues.get(i);
      long dur = c.endMs - c.startMs;
      if (dur >= MIN_MS) continue;
      long limit = i + 1 < cues.size() ? cues.get(i + 1).startMs : c.startMs + MIN_MS;
      long end = Math.min(c.startMs + MIN_MS, limit);
      if (end > c.endMs) c.endMs = end;
    }
  }
}
