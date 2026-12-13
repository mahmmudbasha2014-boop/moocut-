package com.mahmoud.videoeditor;
import java.util.*;
import org.junit.*;
public class SegmentsTest {
 private static List<long[]> h(long... v){List<long[]> l=new ArrayList<>();for(int i=0;i<v.length;i+=2)l.add(new long[]{v[i],v[i+1]});return l;}
 @Test public void noHoles(){List<long[]> k=Segments.keep(1000,9000,h());Assert.assertEquals(1,k.size());Assert.assertEquals(8000,Segments.total(k));}
 @Test public void middleHole(){List<long[]> k=Segments.keep(0,10000,h(3000,5000));Assert.assertEquals(2,k.size());Assert.assertArrayEquals(new long[]{0,3000},k.get(0));Assert.assertArrayEquals(new long[]{5000,10000},k.get(1));}
 @Test public void overlappingAndOutsideHoles(){List<long[]> k=Segments.keep(2000,8000,h(1000,2500,2400,4000,7000,9000,20000,21000));Assert.assertEquals(1,k.size());Assert.assertArrayEquals(new long[]{4000,7000},k.get(0));}
 @Test public void everythingRemoved(){Assert.assertTrue(Segments.keep(0,5000,h(0,6000)).isEmpty());}
 @Test public void tinyPieceDropped(){List<long[]> k=Segments.keep(0,5000,h(50,5000));Assert.assertTrue(k.isEmpty());}
 @Test public void skipOverHoles(){List<long[]> hs=h(3000,5000,5000,6000);Assert.assertEquals(2999,Segments.skip(2999,hs));Assert.assertEquals(6000,Segments.skip(3000,hs));Assert.assertEquals(6000,Segments.skip(5500,hs));Assert.assertEquals(6000,Segments.skip(6000,hs));}

 @Test public void mergeKeepsBothListsSorted(){List<long[]> m=Segments.merge(h(5000,6000),h(1000,2000));Assert.assertEquals(2,m.size());Assert.assertArrayEquals(new long[]{1000,2000},m.get(0));Assert.assertArrayEquals(new long[]{5000,6000},m.get(1));}
 @Test public void mergeJoinsOverlappingAndTouching(){List<long[]> m=Segments.merge(h(1000,3000,4000,5000),h(2000,4500));Assert.assertEquals(1,m.size());Assert.assertArrayEquals(new long[]{1000,5000},m.get(0));}
 @Test public void mergeDropsEmptyRuns(){List<long[]> m=Segments.merge(h(2000,2000),h(3000,2500));Assert.assertTrue(m.isEmpty());}
 @Test public void mergeTakesTheLongerOfTwoNestedRuns(){List<long[]> m=Segments.merge(h(1000,9000),h(3000,4000));Assert.assertEquals(1,m.size());Assert.assertArrayEquals(new long[]{1000,9000},m.get(0));}
 @Test public void silenceCutsThenMergeThenKeepRemovesThePause(){
  float[] pcm=new float[16000*6]; // 6 s at 16 kHz
  for(int i=0;i<pcm.length;i++){int ms=i*1000/16000;boolean quiet=ms>=2000&&ms<4000;pcm[i]=quiet?0f:(float)(0.25*Math.sin(2*Math.PI*220*i/16000.0));}
  List<long[]> cuts=SilenceCuts.cuts(SilenceCuts.levels(pcm,16000),0,1);
  Assert.assertEquals("one pause",1,cuts.size());
  List<long[]> merged=Segments.merge(new ArrayList<>(),cuts);
  long kept=Segments.total(Segments.keep(0,6000,merged));
  Assert.assertTrue("the pause is gone: kept "+kept,kept<=4400);
  Assert.assertTrue("the words stay: kept "+kept,kept>=3000);
 }
}
