package com.mahmoud.videoeditor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Two lanes have to behave like two lanes: independent starts, a fixed cap, and a known draw order. */
public class VideoLanesTest {

  private static List<VideoLanes.Lane> lanes(){
    ArrayList<VideoLanes.Lane> l=new ArrayList<>();
    l.add(new VideoLanes.Lane("a",1000,2000,0));
    return l;
  }

  @Test public void movingOneLaneLeavesTheOtherAlone(){
    List<VideoLanes.Lane> l=lanes();
    l.add(new VideoLanes.Lane("b",3000,1000,0));
    assertTrue(VideoLanes.move(l,0,4000,10000));
    assertEquals("the moved lane is where it was asked to go",4000,l.get(0).startMs);
    assertEquals("the other lane never moves with it",3000,l.get(1).startMs);
  }

  @Test public void aLaneNeverLeavesTheTimeline(){
    List<VideoLanes.Lane> l=lanes();
    VideoLanes.move(l,0,-500,10000);
    assertEquals(0,l.get(0).startMs);
    VideoLanes.move(l,0,99999,10000);
    assertEquals("a lane stops where its own length ends the clip",8000,l.get(0).startMs);
    assertEquals(2000,l.get(0).lenMs);
  }

  @Test public void aFourthLaneIsRefusedAndNothingChanges(){
    List<VideoLanes.Lane> l=new ArrayList<>();
    for(int i=0;i<VideoLanes.MAX_LANES;i++){
      assertTrue(VideoLanes.canAdd(l));
      assertTrue(VideoLanes.add(l,new VideoLanes.Lane("u"+i,i*1000L,500,0)));
    }
    assertFalse("the cap is reported before the tap",VideoLanes.canAdd(l));
    assertFalse("and the add is refused, not applied",VideoLanes.add(l,new VideoLanes.Lane("z",7000,500,0)));
    assertEquals("still exactly the cap",VideoLanes.MAX_LANES,l.size());
    for(int i=0;i<VideoLanes.MAX_LANES;i++){
      assertEquals("no lane was touched",("u"+i),l.get(i).uri);
      assertEquals(i*1000L,l.get(i).startMs);
    }
    assertTrue("and the screen has something to say",VideoLanes.fullText().contains("3"));
  }

  @Test public void aTouchFindsItsOwnRow(){
    assertEquals(0,VideoLanes.rowAt(105,2,100,40));
    assertEquals(1,VideoLanes.rowAt(150,2,100,40));
    assertEquals("above the rows nothing is hit",-1,VideoLanes.rowAt(90,2,100,40));
    assertEquals("past the last row nothing is hit",-1,VideoLanes.rowAt(200,2,100,40));
  }

  @Test public void lanesCompositeInStartOrderAndKeepTheirIndexOnATie(){
    List<VideoLanes.Lane> l=new ArrayList<>();
    l.add(new VideoLanes.Lane("late",5000,1000,0));
    l.add(new VideoLanes.Lane("early",1000,1000,0));
    l.add(new VideoLanes.Lane("earlyToo",1000,1000,0));
    int[] o=VideoLanes.exportOrder(l);
    assertEquals(1,o[0]);
    assertEquals(2,o[1]);
    assertEquals(0,o[2]);
  }

  @Test public void aTrimShiftsWhereTheLaneLandsInTheFileNotWhereItSitsOnTheStrip(){
    VideoLanes.Lane l=new VideoLanes.Lane("a",4000,2000,0);
    long[] w=VideoLanes.exportWindow(l,0,10000);
    assertEquals(4000,w[0]);
    assertEquals(6000,w[1]);
    long[] trimmed=VideoLanes.exportWindow(l,1000,10000);
    assertEquals("the lane is 3 s into the exported file, not 4",3000,trimmed[0]);
    assertEquals(5000,trimmed[1]);
    assertEquals("and it never moved on the strip",4000,l.startMs);
  }

  @Test public void theCompositionPutsTheTopmostLaneFirstAndTheBaseLast(){
    // the first sequence in a Composition is drawn on top; the base clip must therefore be last.
    List<VideoLanes.Lane> l=new ArrayList<>();
    l.add(new VideoLanes.Lane("late",5000,1000,0));
    l.add(new VideoLanes.Lane("early",1000,1000,0));
    l.add(new VideoLanes.Lane("earlyToo",1000,1000,0));
    int[] o=VideoLanes.composeOrder(l);
    assertEquals("the lane drawn last is the one on top, so it comes first",0,o[0]);
    assertEquals(2,o[1]);
    assertEquals(1,o[2]);
    assertEquals("one entry per lane; the base is not a lane",3,o.length);
  }
}
