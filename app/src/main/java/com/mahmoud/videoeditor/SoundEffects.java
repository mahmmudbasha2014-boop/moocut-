package com.mahmoud.videoeditor;

import java.util.List;

/**
 * The built-in sound effects: which ones there are, and where one may be dropped on the timeline.
 *
 * <p>The files are ours — generated for this app, so there is no third-party licence to carry. A sound
 * effect is a moment on the finished timeline, not part of a clip: it plays over whatever is there.
 */
public final class SoundEffects {
  private SoundEffects() { }

  /** The sounds that ship with the app, in the order the panel lists them. */
  public static final String[] NAMES = {"whoosh", "swipe", "pop", "click", "chime", "thud"};

  /** The Arabic name shown under each one. */
  public static String label(String name) {
    if ("whoosh".equals(name)) return "وش";
    if ("swipe".equals(name)) return "سحب";
    if ("pop".equals(name)) return "بوب";
    if ("click".equals(name)) return "نقرة";
    if ("chime".equals(name)) return "رنة";
    if ("thud".equals(name)) return "طرقة";
    return name;
  }

  /** Two effects closer than this would sound like one broken sound. */
  public static final long MIN_GAP_MS = 150;

  /** Whether a sound can go at this moment: inside the project and not on top of another one. */
  public static boolean canPlace(long atMs, long projectMs, List<Long> existing) {
    if (atMs < 0 || projectMs <= 0 || atMs > projectMs - 50) return false;
    if (existing != null) for (Long t : existing) if (Math.abs(t - atMs) < MIN_GAP_MS) return false;
    return true;
  }

  /** Adds it, or returns false and changes nothing. */
  public static boolean place(List<Long> times, long atMs, long projectMs) {
    if (!canPlace(atMs, projectMs, times)) return false;
    times.add(atMs);
    return true;
  }

  /** Removes the effect at that moment — one step, so undo is one step too. */
  public static boolean remove(List<Long> times, long atMs) {
    for (int i = 0; i < times.size(); i++) {
      if (Math.abs(times.get(i) - atMs) < MIN_GAP_MS) { times.remove(i); return true; }
    }
    return false;
  }
}
