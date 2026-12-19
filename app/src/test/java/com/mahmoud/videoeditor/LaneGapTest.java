package com.mahmoud.videoeditor;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class LaneGapTest {
  @Test public void aClipAtTheStartNeedsNoPadding(){
    assertEquals(0,LaneGap.padMs(0));
    assertArrayEquals(new long[]{0,1500},LaneGap.span(0,1500,4200));
  }

  @Test public void aLateClipIsPaddedByItsStart(){
    assertEquals(2500,LaneGap.padMs(2500));
    assertArrayEquals(new long[]{2500,4000},LaneGap.span(2500,1500,4200));
  }

  @Test public void aClipIsNeverPushedOffTheEnd(){
    assertArrayEquals(new long[]{2700,4200},LaneGap.span(9000,1500,4200));
    assertEquals(2700,LaneGap.clampStart(9000,4200,1500));
  }

  @Test public void aNegativeStartSnapsToZero(){
    assertEquals(0,LaneGap.clampStart(-800,4200,1500));
  }

  @Test public void aClipLongerThanTheBaseFillsIt(){
    assertArrayEquals(new long[]{0,4200},LaneGap.span(0,9000,4200));
  }
}
