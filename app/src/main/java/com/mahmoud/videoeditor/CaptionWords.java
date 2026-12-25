package com.mahmoud.videoeditor;

import java.util.ArrayList;
import java.util.List;

/**
 * Captions from the recogniser's own token times instead of from the length of a sentence.
 *
 * <p>A sentence's time spread evenly over its words is wrong wherever the words are not evenly spaced,
 * which is every recitation: the highlight lands on a word that has not been said yet, or on one that was
 * said a second ago. Whisper gives each token its own start and end, so the caption's words carry the times
 * they were actually spoken at.
 *
 * <p>Pure Java with no Android calls, so it is tested on the host.
 */
final class CaptionWords {

  /** One spoken word, with the moment it was said. */
  static final class Word {
    final long startMs;
    long endMs;
    /** A word grows when the recogniser's next piece continues it, so this is not final. */
    String text;
    Word(long startMs, long endMs, String text) {
      this.startMs = startMs;
      this.endMs = endMs;
      this.text = text;
    }
  }

  /** A pause this long between two words starts a new caption: the words are not one phrase. */
  static final long PAUSE_MS = 650;

  /** How far a caption may stay on screen waiting for the next one, so it does not blink off. */
  static final long HOLD_MS = 900;

  private CaptionWords() {}

  /**
   * The tokens of a transcript as words. The recogniser splits words into pieces, and marks the start of a
   * new word with a leading space; a piece without one continues the word before it.
   */
  static List<Word> words(String transcript) {
    List<Word> out = new ArrayList<>();
    if (transcript == null || transcript.isEmpty()) return out;
    for (String line : transcript.split("\n")) {
      String[] p = line.split("\t", 4);
      if (p.length < 4 || !"T".equals(p[0])) continue;
      long s, e;
      try {
        s = Long.parseLong(p[1].trim());
        e = Long.parseLong(p[2].trim());
      } catch (NumberFormatException bad) {
        continue;
      }
      String piece = p[3];
      if (piece.isEmpty()) continue;
      boolean startsWord = piece.startsWith(" ") || piece.startsWith("\u2581") || piece.startsWith("\u0120") || out.isEmpty();
      String text = piece.trim();
      if (text.isEmpty()) continue;
      if (!startsWord && !out.isEmpty()) {
        Word last = out.get(out.size() - 1);
        last.endMs = Math.max(last.endMs, e);
        // Punctuation and a continuing piece are glued back onto the word they belong to.
        last.text = glue(last.text, text);
      } else {
        out.add(new Word(s, e, text));
      }
    }
    return out;
  }

  /** A piece that does not start a word continues the one before it: a subword, or a comma. */
  private static String glue(String word, String piece) {
    return word + piece;
  }

  /**
   * Words grouped into captions that fit on screen: a caption closes at {@link CaptionCues#MAX_CHARS}, after
   * a word that ends a phrase, or when the speaker pauses. Its time is the first word's start to the last
   * word's end, held a little longer when the next caption is far away.
   */
  static List<CaptionOverlay.Cue> cues(List<Word> words) {
    List<CaptionOverlay.Cue> out = new ArrayList<>();
    if (words == null || words.isEmpty()) return out;
    List<Word> line = new ArrayList<>();
    int length = 0;
    for (int i = 0; i < words.size(); i++) {
      Word w = words.get(i);
      boolean roomForIt = length == 0 || length + 1 + w.text.length() <= CaptionCues.MAX_CHARS;
      // A word that starts before the one before it is not a continuation of it: the recogniser gives its
      // tokens in time order, but a backwards jump must still open a new caption instead of being glued onto
      // a word it does not follow. Measured: two tokens out of order ended up as one cue that started at the
      // later word.
      boolean farFromPrevious = !line.isEmpty() && (w.startMs - line.get(line.size() - 1).endMs > PAUSE_MS
          || w.startMs < line.get(line.size() - 1).startMs);
      if (!line.isEmpty() && (!roomForIt || farFromPrevious)) {
        out.add(cue(line));
        line = new ArrayList<>();
        length = 0;
      }
      line.add(w);
      length = length == 0 ? w.text.length() : length + 1 + w.text.length();
      boolean endsPhrase = w.text.endsWith(".") || w.text.endsWith("؟") || w.text.endsWith("!") || w.text.endsWith("،");
      if (endsPhrase) {
        out.add(cue(line));
        line = new ArrayList<>();
        length = 0;
      }
    }
    if (!line.isEmpty()) out.add(cue(line));
    // A caption that ends the moment the next begins flickers; hold it, but never past the next one.
    for (int i = 0; i < out.size() - 1; i++) {
      CaptionOverlay.Cue c = out.get(i);
      long next = out.get(i + 1).startMs;
      if (next > c.endMs) c.endMs = Math.min(next, c.endMs + HOLD_MS);
      if (c.endMs <= c.startMs) c.endMs = c.startMs + 1;
    }
    return out;
  }

  private static CaptionOverlay.Cue cue(List<Word> line) {
    StringBuilder text = new StringBuilder();
    for (Word w : line) {
      if (text.length() > 0) text.append(' ');
      text.append(w.text);
    }
    long start = line.get(0).startMs;
    long end = Math.max(line.get(line.size() - 1).endMs, start + 1);
    return new CaptionOverlay.Cue(start, end, text.toString());
  }

  /** The transcript as words, or the segment lines when the recogniser gave no tokens. */
  static boolean hasTokens(String transcript) {
    if (transcript == null) return false;
    for (String line : transcript.split("\n")) if (line.startsWith("T\t")) return true;
    return false;
  }
}
