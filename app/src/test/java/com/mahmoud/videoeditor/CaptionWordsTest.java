package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Captions must carry the times the words were actually said at, not an even split of the sentence. */
public class CaptionWordsTest {

  /** A transcript the way the recogniser now writes it: a segment line, then a token line per piece. */
  private static String transcript(String... tokens) {
    StringBuilder b = new StringBuilder("S\t0\t3000\t بسم الله الرحمن الرحيم\n");
    for (int i = 0; i < tokens.length; i += 3) {
      b.append("T\t").append(tokens[i]).append('\t').append(tokens[i + 1]).append('\t').append(tokens[i + 2]).append('\n');
    }
    return b.toString();
  }

  @Test public void piecesWithoutALeadingSpaceStayInTheSameWord() {
    List<CaptionWords.Word> w = CaptionWords.words(transcript(
        "0", "400", " بسم",
        "400", "800", " الل",
        "800", "1200", "ه"));
    assertEquals("the two pieces are one word", 2, w.size());
    assertEquals("بسم", w.get(0).text);
    assertEquals("الله", w.get(1).text);
  }

  @Test public void aWordKeepsItsOwnMoment() {
    List<CaptionWords.Word> w = CaptionWords.words(transcript(
        "0", "300", " بسم",
        "2000", "2400", " الله"));
    assertEquals(0, w.get(0).startMs);
    assertEquals(2000, w.get(1).startMs);
  }

  @Test public void captionsAreBuiltFromWordTimesNotFromTheSentenceLength() {
    // Four words spread unevenly across three seconds: an even split would put the third word at 2.25 s.
    List<CaptionWords.Word> words = new ArrayList<>();
    words.add(new CaptionWords.Word(0, 200, "بسم"));
    words.add(new CaptionWords.Word(300, 500, "الله"));
    words.add(new CaptionWords.Word(2600, 2800, "الرحمن"));
    words.add(new CaptionWords.Word(2800, 3000, "الرحيم"));
    List<CaptionOverlay.Cue> cues = CaptionWords.cues(words);
    boolean found = false;
    for (CaptionOverlay.Cue c : cues) {
      if (c.text.contains("الرحمن")) {
        found = true;
        assertTrue("the caption must start when the word starts, not at an even split: " + c.startMs, c.startMs >= 2000);
      }
    }
    assertTrue("no caption carried the word", found);
  }

  @Test public void aPauseStartsANewCaption() {
    List<CaptionWords.Word> words = new ArrayList<>();
    words.add(new CaptionWords.Word(0, 300, "السلام"));
    words.add(new CaptionWords.Word(350, 600, "عليكم"));
    words.add(new CaptionWords.Word(2500, 2800, "ومرحبا"));
    List<CaptionOverlay.Cue> cues = CaptionWords.cues(words);
    assertTrue("a 1.9 s pause must break the caption, got " + cues.size() + " cue(s)", cues.size() >= 2);
  }

  @Test public void everyWordSurvivesAndTheTimesOnlyMoveForward() {
    List<CaptionWords.Word> words = new ArrayList<>();
    String[] text = {"هذا", "نص", "طويل", "جدا", "من", "التعرف", "على", "الكلام", "يحتاج", "إلى", "تقسيم"};
    long t = 0;
    for (String s : text) {
      words.add(new CaptionWords.Word(t, t + 300, s));
      t += 350;
    }
    List<CaptionOverlay.Cue> cues = CaptionWords.cues(words);
    StringBuilder joined = new StringBuilder();
    long lastEnd = -1;
    for (CaptionOverlay.Cue c : cues) {
      assertTrue("a caption longer than the screen allows: " + c.text, c.text.length() <= CaptionCues.MAX_CHARS);
      assertTrue("a caption with no time", c.endMs > c.startMs);
      assertTrue("captions must not go backwards", c.startMs >= lastEnd);
      lastEnd = c.endMs;
      if (joined.length() > 0) joined.append(' ');
      joined.append(c.text);
    }
    assertEquals("no word may be lost or added", String.join(" ", text), joined.toString());
  }

  /** The recogniser gives its tokens in time order; if it ever does not, a word that starts before the one
   *  before it must open a new caption instead of being glued into it. Before this, two tokens written out of
   *  order produced one cue that started at the later word. */
  @Test public void aWordThatStartsBeforeTheOneBeforeItOpensANewCaption() {
    List<CaptionOverlay.Cue> cues = CaptionWords.cues(CaptionWords.words(
        transcript("6000", "6001", " في", "2000", "2500", " بعدين")));
    assertEquals("a backwards jump must not be glued onto the word before it", 2, cues.size());
    long first = Math.min(cues.get(0).startMs, cues.get(1).startMs);
    assertEquals("both words must still be there", 2000, first);
  }

  @Test public void aTranscriptWithoutTokensIsRecognisedAsSuch() {
    assertFalse(CaptionWords.hasTokens("0\t1000\tكلام\n"));
    assertTrue(CaptionWords.hasTokens(transcript("0", "300", " كلام")));
    // The segment reader is checked in CaptionParseTest: CaptionOverlay carries Android types, so reading it
    // needs the Android test runner, and a plain JVM test dies on the stub. That is what this line taught us.
  }
}
