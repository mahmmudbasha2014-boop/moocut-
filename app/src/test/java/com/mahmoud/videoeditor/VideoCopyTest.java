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
}
