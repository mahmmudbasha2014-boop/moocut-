package com.mahmoud.videoeditor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** A copy of a video that is still being written must not be accepted as the video. */
public class VideoCopyTest {

  @Test public void aShortCopyIsNotTheFile() {
    assertFalse("2.2 MB of a 20 MB clip is a fragment", VideoCopy.looksComplete(2273953L, 20000000L));
  }

  @Test public void aWholeCopyIsTheFile() {
    assertTrue(VideoCopy.looksComplete(20000000L, 20000000L));
    assertTrue("a provider that rounds its size must not fail the copy", VideoCopy.looksComplete(20000001L, 20000000L));
  }

  @Test public void anEmptyCopyIsNeverAccepted() {
    assertFalse(VideoCopy.looksComplete(0L, 0L));
    assertFalse(VideoCopy.looksComplete(0L, 5000L));
  }

  @Test public void aProviderThatDoesNotDeclareASizeCannotBeChecked() {
    assertTrue("with no declared size, bytes are all that can be asked", VideoCopy.looksComplete(1234L, -1L));
  }

  @Test public void aClipCutAtEightSecondsStillOpensAndIsStillWrong() {
    // The case a declared size cannot catch: the file opens and has a length, and it is not the whole clip.
    assertFalse("a 20 s clip cut at 8 s must not pass", VideoCopy.durationMatches(8000L, 20000L));
  }

  @Test public void aCopyAsLongAsTheSourceIsAccepted() {
    assertTrue(VideoCopy.durationMatches(20000L, 20000L));
    assertTrue("a container may be a little longer than its picture", VideoCopy.durationMatches(20500L, 20000L));
  }

  @Test public void aFileWithNoLengthIsNotAVideo() {
    assertFalse(VideoCopy.durationMatches(0L, 20000L));
    assertFalse(VideoCopy.durationMatches(-1L, 20000L));
  }

  @Test public void aSourceThatDoesNotSayItsLengthCannotBeChecked() {
    assertTrue(VideoCopy.durationMatches(8000L, -1L));
  }
}
