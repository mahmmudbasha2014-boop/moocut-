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
}
