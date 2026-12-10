package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ExportHintsTest {

  @Test public void everyKnownCodeHasItsOwnAdvice() {
    String a = ExportHints.forCode(1001);
    String b = ExportHints.forCode(7002);
    String c = ExportHints.forCode(7003);
    String d = ExportHints.forCode(1003);
    assertTrue("1001 advice should mention the audio track", a.contains("الصوت"));
    assertTrue("7002 advice should offer a lower quality", b.contains("٧٢٠p"));
    assertTrue("7003 advice should mention free space", c.contains("مساحة"));
    assertTrue("1003 advice should say to pick the file again", d.contains("الفيديو تاني"));
    assertEquals("four codes must not share one sentence", 4, new java.util.HashSet<>(java.util.Arrays.asList(a, b, c, d)).size());
  }

  @Test public void unknownCodeStillGivesUsefulAdvice() {
    assertTrue(ExportHints.forCode(9999).contains("جودة أقل"));
  }

  @Test public void messageCarriesTheCode() {
    assertTrue(ExportHints.message(7002).contains("7002"));
    assertTrue(ExportHints.message(7002).startsWith("التصدير فشل"));
  }
}
