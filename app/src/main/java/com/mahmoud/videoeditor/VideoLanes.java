package com.mahmoud.videoeditor;

import java.util.ArrayList;
import java.util.List;

/**
 * The video lanes above the base clip: how many there are, where each one sits, and the order they are
 * composited in. The strip, the drag and the export all read the same list, so a block that is drawn
 * somewhere is a block that exports there.
 *
 * <p>Kept free of Android types so the arithmetic can be tested without a screen: the drawing code owns
 * pixels, this owns milliseconds.
 */
public final class VideoLanes {
  private VideoLanes(){}

  /** More lanes than this and the strip rows stop being finger-sized. */
  public static final int MAX_LANES = 3;

  /** One clip on its own lane: where it starts, how long it shows, and where it starts inside its file. */
  public static final class Lane {
    public String uri = "";
    public long startMs, lenMs, inMs;

    public Lane(){}
    public Lane(String uri,long startMs,long lenMs,long inMs){
      this.uri=uri;this.startMs=startMs;this.lenMs=lenMs;this.inMs=inMs;
    }

    /** The same lane with its start moved, never off the timeline. */
    public Lane movedTo(long want,long baseMs){
      return new Lane(uri,LaneGap.clampStart(want,baseMs,lenMs),lenMs,inMs);
    }

    public long[] span(long baseMs){return LaneGap.span(startMs,lenMs,baseMs);}
  }

  public static boolean canAdd(List<Lane> lanes){return lanes.size()<MAX_LANES;}

  /** Adds a lane, or refuses and changes nothing. Replacing a lane in silence would delete work the
      person already placed, and they would only find out when the clip was gone. */
  public static boolean add(List<Lane> lanes,Lane lane){
    if(lanes.size()>=MAX_LANES)return false;
    lanes.add(lane);
    return true;
  }

  /** What the screen says when the cap is reached. One place, so the button and the message never disagree. */
  public static String fullText(){return "الحد " + MAX_LANES + " مسارات";}

  public static boolean remove(List<Lane> lanes,int index){
    if(index<0||index>=lanes.size())return false;
    lanes.remove(index);
    return true;
  }

  /** Moves one lane, leaving the others exactly where they are. */
  public static boolean move(List<Lane> lanes,int index,long want,long baseMs){
    if(index<0||index>=lanes.size())return false;
    lanes.set(index,lanes.get(index).movedTo(want,baseMs));
    return true;
  }

  /**
   * The order the sequences go into the Composition: the FIRST sequence is drawn on top and the last is
   * the background, so the topmost lane comes first and the base clip goes last (see {@link #exportOrder}
   * for the bottom-up order). Measured on the emulator, not assumed: run 50787063730.
   */
  public static int[] composeOrder(List<Lane> lanes){
    int[] up=exportOrder(lanes);
    int[] top=new int[up.length];
    for(int i=0;i<up.length;i++)top[i]=up[up.length-1-i];
    return top;
  }

  /** Which lane row a touch at y lands on, or -1. Rows are drawn top to bottom in list order. */
  public static int rowAt(float y,int count,float top,float rowHeight){
    if(count<=0||rowHeight<=0)return -1;
    float rel=y-top;
    if(rel<0)return -1;
    int i=(int)(rel/rowHeight);
    return i>=0&&i<count?i:-1;
  }

  /** Lanes composited bottom-up: earlier starts draw first, and a tie keeps the older lane under the newer. */
  public static int[] exportOrder(List<Lane> lanes){
    ArrayList<Integer> idx=new ArrayList<>();
    for(int i=0;i<lanes.size();i++)idx.add(i);
    idx.sort((a,b)->{
      int c=Long.compare(lanes.get(a).startMs,lanes.get(b).startMs);
      return c!=0?c:Integer.compare(a,b);
    });
    int[] out=new int[idx.size()];
    for(int i=0;i<out.length;i++)out[i]=idx.get(i);
    return out;
  }

  /** Where a lane lands in the exported file once the clip starts at trimStartMs. */
  public static long[] exportWindow(Lane lane,long trimStartMs,long baseMs){
    long[] sp=lane.span(baseMs);
    long s=Math.max(0,sp[0]-trimStartMs);
    long e=Math.max(s,sp[1]-trimStartMs);
    return new long[]{s,e};
  }
}
