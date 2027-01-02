package com.mahmoud.videoeditor;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;

/** Draggable start/end handles over a clip strip, with a playhead. Time axis runs left to right. */
public class TrimBar extends View {
 public interface Listener{void onChanged(long startMs,long endMs,boolean movedStart,boolean finished);}
 static final long MIN_MS=100;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final float d=getResources().getDisplayMetrics().density;
 private long duration,startMs,endMs,playMs=-1;
 private int dragging=0; // 1 start, 2 end
 private Listener listener;
 public interface Scrub{void onScrub(long ms);}
 private Scrub scrub; private Bitmap[] thumbs; private boolean scrubbing;
 // the strip (bands, ruler, thumbs, audio, text lane) is cached in a bitmap so a moving playhead or a
 // dragging handle only repaints the cheap vector layer on top of it
 private Bitmap base; private boolean baseDirty=true; private long[] sfxMs=new long[0];
 private final Rect dst=new Rect(); private final RectF rf=new RectF();
 private String selCache=""; private long selA=-1,selB=-1;
 public void setScrubListener(Scrub s){scrub=s;}
 /** Called once when the finger lifts after a scrub, so the exact frame can be fetched without slowing the drag. */
 public interface ScrubEnd{void onScrubEnd(long ms);}
 private ScrubEnd scrubEnd;
 public void setScrubEndListener(ScrubEnd s){scrubEnd=s;}
 public void setThumbs(Bitmap[] t){thumbs=t;baseDirty=true;invalidate();}
 public TrimBar(Context c){super(c);}
 public void setListener(Listener l){listener=l;}
 public void setDuration(long ms){thumbs=null;duration=ms;startMs=0;endMs=ms;playMs=-1;baseDirty=true;invalidate();}
 public void setRange(long s,long e){if(duration<=0)return;startMs=Math.max(0,Math.min(s,duration));endMs=Math.max(startMs+1,Math.min(e,duration));invalidate();}
 private java.util.List<long[]> holes=new java.util.ArrayList<>(); private long titleA=-1,titleB=-1;
 public void setHoles(java.util.List<long[]> h){holes=new java.util.ArrayList<>(h);baseDirty=true;invalidate();}
 public void setTitleSpan(long a,long b){titleA=a;titleB=b;baseDirty=true;invalidate();}
 private java.util.List<Long> splits=new java.util.ArrayList<>(); private long segA=-1,segB=-1;
 public void setSplits(java.util.List<Long> l){splits=new java.util.ArrayList<>(l);baseDirty=true;invalidate();}
 public void setSegment(long a,long b){segA=a;segB=b;invalidate();}
 public void setPlayhead(long ms){playMs=ms;invalidate();}
 private String audioName=""; private long audioMs=0; private long audioStartMs=0;
 /** Told where the person dropped the music block, so the export mixes it in at that point. */
 public interface AudioMover{void onAudioMoved(long startMs);}
 private AudioMover audioMover;
 public void setAudioMover(AudioMover m){audioMover=m;}
 /** Told where the person dropped the text block, so the title moves with it. */
 public interface TitleMover{void onTitleMoved(long startMs);}
 private TitleMover titleMover;
 public void setTitleMover(TitleMover m){titleMover=m;}
 public long titleStart(){return titleA;} public long titleEnd(){return titleB;}
 public long audioStartMs(){return audioStartMs;}
 private float[] wave; private long waveMs=0; private float clipVol=1f; private float waveFloorDb=-60f, waveMaxDb=0f; private int waveState=0;
 /** The video lanes above the base clip: one row each, in list order, the way the export reads them. */
 private java.util.List<VideoLanes.Lane> lanes=new java.util.ArrayList<>(); private long laneBaseMs=0;
 /** Size of the open clip's picture, shown under the video row's name so a row says what it is. */
 private String srcSize="";
 public void setSourceSize(String s){srcSize=s==null?"":s;baseDirty=true;invalidate();}
 /** Told which lane the person moved and where, so the model and the export follow the same list. */
 public interface LaneMover{void onLaneMoved(int index,long startMs);}
 private LaneMover laneMover;
 public void setLaneMover(LaneMover m){laneMover=m;}
 public int laneCount(){return lanes.size();}
 public long laneStart(int i){return i>=0&&i<lanes.size()?lanes.get(i).startMs:0;}
 /** Height of one lane row, and the space before it. Every row of the strip uses these two numbers. */
 private float laneRowH(){return 19*d;}
 private float laneTop(){return 20*d+40*d+3*d+16*d+3*d+18*d+3*d;}
 /** Which lane row a touch at y lands on, or -1. Rows are drawn top to bottom in list order. */
 private int laneRowAt(float y){return VideoLanes.rowAt(y,lanes.size(),laneTop(),laneRowH());}
 /** Replaces the lane list. The bar grows a row per lane, so the caller gets a layout pass. */
 public void setLanes(java.util.List<VideoLanes.Lane> l,long baseMs){
  boolean grew=l.size()!=lanes.size();
  lanes=new java.util.ArrayList<>(l);laneBaseMs=Math.max(1,baseMs>0?baseMs:duration);baseDirty=true;invalidate();
  if(grew)requestLayout();
 }
 /** The clip's own audio levels, one dBFS value per 20 ms window, plus the clip length they cover. */
 public void setWave(float[] w,long ms){wave=w;waveMs=ms;waveState=w!=null&&w.length>0?1:0;waveFloorDb=-60f;waveMaxDb=0f;
  if(w!=null&&w.length>0){
    /* Scale to what the clip actually contains: the loudest window, and the quiet-but-not-silent
       windows (5th percentile above -70 dBFS). A fixed -60..0 window flattened every loud clip
       into one thickness. */
    float mx=-200f;int live=0;for(float f:w){if(f>mx)mx=f;if(f>-70f)live++;}
    if(mx<-120f)mx=-60f;
    float fl=mx-36f;
    if(live>=8){float[] v=new float[live];int k=0;for(float f:w)if(f>-70f)v[k++]=f;
      java.util.Arrays.sort(v);fl=v[Math.max(0,(int)(v.length*0.05f))];}
    if(mx-fl<6f)fl=mx-6f;   /* a clip with almost no dynamic range still gets a visible shape */
    if(fl<-70f)fl=-70f;
    waveMaxDb=mx;waveFloorDb=fl;}
  baseDirty=true;invalidate();}
 /** 0..1 volume of the clip's own sound, drawn as a level line over the waveform. */
 public void setClipVolume(float v){clipVol=v;baseDirty=true;invalidate();}

 /** 0 unknown, 1 the clip has sound, 2 the clip has no audio track at all. */
 public void setNoAudio(boolean no){waveState=no?2:0;baseDirty=true;invalidate();}
 /** Name and length of the music file, drawn as its own lane under the video lane. */
 public void setAudio(String name,long ms){setAudio(name,ms,audioStartMs);}
 /** The music block: its name, the file's length, and where it starts on the timeline. */
 public void setAudio(String name,long ms,long startMs){audioName=name==null?"":name;audioMs=ms;audioStartMs=Math.max(0,startMs);baseDirty=true;invalidate();}
 public long startMs(){return startMs;}public long endMs(){return endMs;}
 /** Text in the bubble above the playhead: mm:ss of the current position. */
 /** أرقام لاتينية زي ما محمود طلب. كانت بتحوّل «0:01» لـ«0:01» و«4.0» لـ«4.0»
  *  في نفس الشاشة اللي فيها «1080p» لاتيني. pass-through، والنداءات زي ما هي. */
 static String ar(String v){return v;}
 /** mm:ss for a length, the same shape the timeline uses everywhere else. */
 static String clockMs(long ms){long s=Math.max(0,ms)/1000;return (s/60)+":"+String.format(java.util.Locale.US,"%02d",s%60);}
 /* الشريحة بتقرا نفس ثانية الساعة: التقريب للنقطة الواحدة بدل القص. 19.987 ث كانت بتطلع
    «0:19» على الشريحة و«00:20» على الساعة في نفس الصورة. */
 String bubbleText(){long ms=playMs>=0?Math.min(playMs,duration):0;long s=ms/1000;/* floor: الوقت المعروض لازم يبقى وقت حقيقي — التقريب بيعرض ثانية لسه ما وصلناهاش */return (s/60)+":"+String.format(java.util.Locale.US,"%02d",s%60);}
 /* The whole clip always fits the width, like a normal editor timeline: a bar that cannot show the end of
    the clip is not a timeline. Very short clips are capped so they do not stretch to a silly scale. */
 /** How far in the strip can be pinched. The whole clip is 1; at the top a second is about a tenth of the
   width, which is the precision a cut needs on a five minute clip. */
 static final float MAX_ZOOM = 8f;
 private float zoom = 1f;
 /** The left edge of the visible window, in clip time, while zoomed in. */
 private float panMs = 0f;
 /** The unzoomed scale: the whole clip fits the width, like a normal editor timeline. */
 /* The strip keeps clear of the screen edges. The handles sit 7 dp outside the strip, so with the old 30 dp
    per side an end handle sat 23 dp from the edge - inside the system back gesture on a phone with a wide
    gesture inset, and a drag from there both moved the handle and left the app (run 52346450077). 48 dp per
    side puts the handle 41 dp in, clear of the gesture, and the strip still spans the same width. */
 static final float SIDE_INSET_DP = 68f;
 /* The margin that holds the row names and the handles, never more than a quarter of the bar on each side:
    on a narrow bar 68 dp of margin left the strip itself too thin to drag (312 px wide bar, run 53291913905:
    a drag at a quarter of the width landed in the margin, so the playhead stayed at 0:00). */
 private float insetPx(){float want=SIDE_INSET_DP*d,max=getWidth()*0.225f;return Math.min(want,max);}
 /** How much of the bar the draggable strip gets: the test asks for it instead of recomputing the margin. */
 float stripWidthForTest(){return getWidth()-2*insetPx();}
 long playheadForTest(){return playMs;}
 float xForTest(long ms){return x(ms);}
 private float fitPpm(){float fit=(getWidth()-2*insetPx())/Math.max(1f,duration);return Math.min(400*d/1000f,fit);}
 private float ppm(){return fitPpm()*zoom;}
 private void clampPan(){float viewMs=getWidth()/Math.max(0.0001f,ppm());panMs=Math.max(0f,Math.min(Math.max(0f,duration-viewMs),panMs));}
 /** Zoom around a point on screen: the moment under that point stays under it, so the person does not lose
   the place they were looking at. */
 void zoomAround(float focusX,float factor){
  long anchor=ms(focusX);
  float nz=Math.max(1f,Math.min(MAX_ZOOM,zoom*factor));
  if(nz==zoom)return;
  zoom=nz;
  if(zoom<=1.0001f){panMs=0f;}else{panMs=anchor-focusX/Math.max(0.0001f,ppm());clampPan();}
  baseDirty=true;invalidate();
 }
 void panBy(float dxPx){if(zoom<=1.0001f)return;panMs-=dxPx/Math.max(0.0001f,ppm());clampPan();baseDirty=true;invalidate();}
 float zoomForTest(){return zoom;}
 long msAtForTest(float x){return ms(x);}
 void zoomReset(){zoom=1f;panMs=0f;baseDirty=true;invalidate();}
 /** Ruler step for this clip's length: dense on a short clip, coarse on a long one, so labels never pile up. */
 private long tickMs(){return duration<30000?5000:duration<120000?15000:duration<600000?30000:60000;}
 /** The step actually drawn: the rule above, widened until two labels are far enough apart to read. */
 /* On a narrow bar the badge eats the right end, so the marks have to be further apart: at 30 dp the last two
    labels ran under «المختار 24.0 ث» (320 px screenshot). A wider gap on narrow bars gives 0:00 · 0:10 · 0:20. */
 private long labelStep(){long s=tickMs();float minGap=(getWidth()<400*d?44f:30f)*d;while(s*ppm()<minGap&&s<duration)s*=2;return s;}
 private float left(){return zoom<=1.0001f?(getWidth()-duration*ppm())/2f:-panMs*ppm();}
 private float x(long ms){return left()+ms*ppm();}
 private long ms(float x){return Math.max(0,Math.min(duration,Math.round((x-left())/ppm())));}
 private float lastX;
 /** Two fingers pinch the strip; the zoom keeps the moment under the pinch under the fingers. */
 private float pinchX=-1e8f;
 private final android.view.ScaleGestureDetector scaleDetector=new android.view.ScaleGestureDetector(getContext(),new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener(){
  @Override public boolean onScale(android.view.ScaleGestureDetector g){zoomAround(g.getFocusX(),g.getScaleFactor());return true;}
 });
 private static float avgX(MotionEvent e){float s=0;for(int i=0;i<e.getPointerCount();i++)s+=e.getX(i);return s/Math.max(1,e.getPointerCount());}
 private int laneDrag=-1; private float laneDragX=0; private long laneDragStart=0;
 /** One colour per lane, so two lanes with different places on the timeline never look the same. */
 private static final int[] LANE_COLORS={0xff4c1d95,0xff0f766e,0xff9a3412};
 private boolean auDrag=false; private float auDragX=0; private long auDragStart=0;
 private boolean txDrag=false; private float txDragX=0; private long txDragStart=0;
 /* Captions as blocks on the text lane: {start,end} in source time, plus the offset they were made at.
    They sit by absolute position on the timeline, not inside the selection. */
 private long[][] cueSpans; private long cueBase=0; private int cueDrag=-1; private long cueDragStart=0;
 public interface CueMover{void onCueMoved(int index,long newStartMs);}
 private CueMover cueMover;
 public void setCueMover(CueMover m){cueMover=m;}
 public void setCues(long[][] spans,long baseMs){cueSpans=spans;cueBase=Math.max(0,baseMs);baseDirty=true;invalidate();}
 /** Where the sound effects sit on the finished timeline: a mark on the audio row at each one's moment. */
 public void setSfx(long[] times){sfxMs=times==null?new long[0]:times;baseDirty=true;invalidate();}
 private int cueAt(float x){if(cueSpans==null)return -1;for(int i=0;i<cueSpans.length;i++){float a=x(cueBase+cueSpans[i][0]),b=x(cueBase+cueSpans[i][1]);if(x>=a-2*d&&x<=b+2*d)return i;}return -1;}
 /** True when the touch lands on the music block, so it can be dragged along the timeline. */
 /** True when the touch lands on the text block, so it can be dragged along the timeline. */
 private boolean inTitleRow(float y){float top=20*d,bot=top+40*d,wTop=bot+3*d,wBot=wTop+16*d,aTop=wBot+3*d,aBot=aTop+18*d;float tTop=(lanes.isEmpty()?aBot:aBot+3*d+lanes.size()*laneRowH())+3*d;return y>=tTop-3*d&&y<=getHeight();}
 private boolean inAudioRow(float y){float top=20*d,bot=top+40*d,wTop=bot+3*d,wBot=wTop+16*d,aTop=wBot+3*d,aBot=aTop+18*d;return y>=aTop-4*d&&y<=aBot+4*d;}
 /** True when the touch lands on the second video lane's row, so it can be dragged along the timeline. */

 @Override protected void onMeasure(int w,int h){setMeasuredDimension(View.getDefaultSize(0,w),(int)(126*d+lanes.size()*laneRowH()));}
 @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);baseDirty=true;}
 @Override protected void onDraw(Canvas c){
  if(duration<=0)return;
  float top=20*d,bot=top+40*d;
  float wTop=bot+3*d,wBot=wTop+16*d;
  float aTop=wBot+3*d,aBot=aTop+18*d;
  if(baseDirty||base==null||base.getWidth()!=getWidth()||base.getHeight()!=getHeight())rebuildBase();
  if(base!=null)c.drawBitmap(base,0,0,null);
  // --- dynamic layer: selection, handles, playhead, bubble ---
  float a=x(startMs),b=x(endMs),x0=x(0),x1=x(duration);
  if(thumbs!=null&&thumbs.length>0){p.setStyle(Paint.Style.FILL);p.setColor(0xaa0f172a);c.drawRect(x0,top,a,bot,p);c.drawRect(b,top,x1,bot,p);}
  if(wave!=null&&wave.length>0){p.setStyle(Paint.Style.FILL);p.setColor(0xb30f172a);c.drawRect(x0,wTop,a,wBot,p);c.drawRect(b,wTop,x1,wBot,p);}
  if(segA>=0&&segB>segA){float sx0=x(segA),sx1=x(segB);p.setStyle(Paint.Style.STROKE);p.setColor(0xff22d3ee);p.setStrokeWidth(3*d);c.drawRect(sx0+1.5f*d,top+1.5f*d,sx1-1.5f*d,bot-1.5f*d,p);p.setStyle(Paint.Style.FILL);}
  p.setStyle(Paint.Style.FILL);p.setColor(0xffffffff);p.setStrokeWidth(2*d);c.drawLine(a,top,b,top,p);c.drawLine(a,bot,b,bot,p);
  float hw=14*d;
  /* The handles sit beside the strip, not on it: drawn inside, the start handle covered the first frame of
     the clip, which is exactly the frame a person looks at when they cut. */
  rf.set(a-hw-7*d,top-2*d,a-7*d,bot+2*d);c.drawRoundRect(rf,4*d,4*d,p);
  rf.set(b+7*d,top-2*d,b+hw+7*d,bot+2*d);c.drawRoundRect(rf,4*d,4*d,p);
  p.setColor(0xff0f172a);float cy=(top+bot)/2;c.drawRect(a-hw-7*d+4*d,cy-8*d,a-hw-7*d+6*d,cy+8*d,p);c.drawRect(b+7*d+hw-6*d,cy-8*d,b+7*d+hw-4*d,cy+8*d,p);
  float rulerTop=3*d;
  if(selA!=startMs||selB!=endMs){selA=startMs;selB=endMs;selCache="المختار "+ar(String.format(java.util.Locale.US,"%.1f",(endMs-startMs)/1000.0))+" ث";}
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(10*d);p.setTextAlign(Paint.Align.LEFT);
  /* Measured with the same bold face it is drawn with: measuring regular and drawing bold made the
     badge wider than the space reserved for it, so its last word ran off the screen. */
  float swDraw=p.measureText(selCache);
  /* Reserve room for the widest value this badge can ever show, not for the one on screen right now:
     a longer selection pushed the last word off the edge. The badge is placed against that reserve, but
     labels are only kept clear of the text actually drawn, so the reserve does not eat a label. */
  float sw2=swDraw;
  float sx2=getWidth()-sw2-16*d;if(sx2<x0+4*d)sx2=x0+4*d;
  float badgeL=sx2,badgeR=sx2+swDraw;
  /* Until a position is known, no playhead is drawn: a line in the middle with a 0:00 bubble reads as a
     place the clip is not, and it does not share the ruler's coordinates. */
  boolean head=playMs>=0;
  float px=head?x(Math.min(playMs,duration)):-1e4f;
  String tt=bubbleText();
  p.setTypeface(Typeface.DEFAULT_BOLD);float tw2=p.measureText(tt);
  float bx=px-tw2/2-4*d;if(head)bx=Math.max(2*d,Math.min(getWidth()-tw2-8*d,bx));
  p.setTypeface(Typeface.DEFAULT);p.setTextSize(10*d);p.setColor(0xff94a3b8);
  /* The last mark is placed first, nudged left until it clears the badge: a ruler whose final mark is
     missing lies about where the clip ends. Earlier labels then keep clear of it. */
  long step=labelStep();long lastT=(duration/step)*step;float lastLw,lastLx;
  String lastLb;
  /* When the last mark has to be nudged left to clear the badge and would then land on the mark before it,
     the step doubles instead of the label going missing: 0:00 · 0:10 · 0:20, never 0:00 · 0:05 · 0:10 · 0:20. */
  for(int guard=0;;guard++){
   lastT=(duration/step)*step;
   lastLb=(lastT/60000)+":"+String.format(java.util.Locale.US,"%02d",(lastT/1000)%60);
   lastLw=p.measureText(lastLb);lastLx=x(lastT)+3*d;
   /* A real gap, not a hairline: the badge and the last time mark were touching, so they read as one run-on
      line. Ten dp keeps them two separate things. */
   if(lastLx+lastLw>badgeL-10*d)lastLx=Math.max(x0,badgeL-10*d-lastLw);
   long prevT=lastT-step;
   if(prevT>0&&guard<6){String pl=(prevT/60000)+":"+String.format(java.util.Locale.US,"%02d",(prevT/1000)%60);
    if(x(prevT)+3*d+p.measureText(pl)>lastLx-4*d){step*=2;if(step>duration)break;continue;}}
   break;}
  boolean lastDrawn=false;
  if(!(lastLx+lastLw>bx-2*d&&lastLx<bx+tw2+10*d)){c.drawText(lastLb,lastLx,rulerTop+8*d,p);lastDrawn=true;}
  float lastLabelR=-1e9f;
  for(long t=0;t<lastT;t+=step){float tx=x(t);if(tx<-20*d||tx>getWidth()+20*d)continue;String lb=(t/60000)+":"+String.format(java.util.Locale.US,"%02d",(t/1000)%60);float lx=tx+3*d;float lw=p.measureText(lb);
   if(lx+lw>bx-2*d&&lx<bx+tw2+10*d)continue;
   /* The bubble already says this time: a label under it is the same number drawn twice, and it showed
      through around the bubble. */
   if(head&&Math.abs(t-playMs)<300)continue;
   /* A label that would run under the selected-length badge is not drawn: half a number behind a badge is
      worse than no number. */
   if(lx+lw>badgeL-6*d)continue;
   if(lastDrawn&&lx+lw>lastLx-4*d)continue;
   if(lx<lastLabelR+4*d)continue;
   c.drawText(lb,lx,rulerTop+8*d,p);lastLabelR=lx+lw;}
  if(head){
   /* The playhead is drawn before the handles so a handle at 0:00 stays visible instead of being
      covered by the line. */
   p.setColor(0xffffffff);c.drawRect(px-d,rulerTop,px+d,getHeight()-2*d,p);
   p.setStyle(Paint.Style.FILL);p.setColor(0xffffffff);
   rf.set(a-hw-7*d,top-2*d,a-7*d,bot+2*d);c.drawRoundRect(rf,4*d,4*d,p);
   rf.set(b+7*d,top-2*d,b+hw+7*d,bot+2*d);c.drawRoundRect(rf,4*d,4*d,p);
   p.setColor(0xff0f172a);float cy2=(top+bot)/2;c.drawRect(a-hw-7*d+4*d,cy2-8*d,a-hw-7*d+6*d,cy2+8*d,p);c.drawRect(b+7*d+hw-6*d,cy2-8*d,b+7*d+hw-4*d,cy2+8*d,p);
   p.setColor(0xff22d3ee);rf.set(px-6*d,rulerTop,px+6*d,rulerTop+7*d);c.drawRoundRect(rf,2*d,2*d,p);
   p.setColor(0xff0f172a);c.drawRect(bx-1*d,rulerTop-1*d,bx+tw2+9*d,rulerTop+12*d,p);
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(10*d);
   rf.set(bx,rulerTop-1*d,bx+tw2+8*d,rulerTop+11*d);
   p.setColor(0xff22d3ee);c.drawRoundRect(rf,3*d,3*d,p);
   p.setColor(0xff0f172a);c.drawText(tt,bx+4*d,rulerTop+8*d,p);
   p.setTypeface(Typeface.DEFAULT);
  }
  /* The badge is anchored to the right margin and measured with the paint it is drawn with, one line above
     the draw: measured elsewhere, the last word ran past the badge and off the screen edge, and the tail of
     «ث» was cut so the word read «ت». */
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(10*d);p.setTextScaleX(1f);p.setTextAlign(Paint.Align.RIGHT);
  float bw=p.measureText(selCache),br=getWidth()-8*d,bl=br-bw-12*d;
  if(bl<x0+4*d)bl=x0+4*d;
  rf.set(bl,1.5f*d,br,16.5f*d);
  p.setColor(0xff0f172a);c.drawRoundRect(rf,3*d,3*d,p);
  p.setColor(0xffe2e8f0);c.drawText(selCache,br-6*d,12.5f*d,p);
  p.setTextAlign(Paint.Align.LEFT);p.setTypeface(Typeface.DEFAULT);
 }
 /** Everything that only changes when the clip, its marks or the zoom change. */
 private void rebuildBase(){
  int w=getWidth(),h=getHeight();
  if(w<=0||h<=0)return;
  if(base==null||base.getWidth()!=w||base.getHeight()!=h){if(base!=null)base.recycle();base=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);}
  Canvas c=new Canvas(base);c.drawColor(0x00000000);
  float rulerTop=3*d,rulerBot=18*d;
  float top=20*d,bot=top+40*d;
  float wTop=bot+3*d,wBot=wTop+16*d;
  float aTop=wBot+3*d,aBot=aTop+18*d;
  float oTop=aBot+3*d,oBot=oTop+16*d;
  float tTop=(lanes.isEmpty()?aBot:aBot+3*d+lanes.size()*laneRowH())+3*d,tBot=getHeight()-3*d;
  float x0=x(0),x1=x(duration);
  p.setStyle(Paint.Style.FILL);p.setColor(0xff1e293b);c.drawRect(x0,top,x1,bot,p);
  p.setColor(0xff94a3b8);p.setTextSize(10*d);
  {long step=labelStep();float gap=step*ppm();
   if(gap>=3*d)for(long t=0;t<=duration;t+=step){float tx=x(t);if(tx<-20*d||tx>w+20*d)continue;c.drawRect(tx-0.5f*d,rulerTop+6*d,tx+0.5f*d,rulerBot,p);}
   else{float tx=x(0);c.drawRect(tx-0.5f*d,rulerTop+6*d,tx+0.5f*d,rulerBot,p);}}
  if(thumbs!=null&&thumbs.length>0){float tw=(x1-x0)/thumbs.length;
   for(int i=0;i<thumbs.length;i++){if(thumbs[i]==null)continue;dst.set(Math.round(x0+i*tw),(int)top,Math.round(x0+(i+1)*tw),(int)bot);c.drawBitmap(thumbs[i],null,dst,null);}
  }else{p.setColor(0xff2c5f5b);c.drawRect(x0,top,x1,bot,p);}
  p.setColor(0xff16202c);c.drawRect(x0,wTop,x1,wBot,p);
  if(wave!=null&&wave.length>0&&waveMs>0){float mid=(wTop+wBot)/2f,amp=(wBot-wTop)/2f-1.5f*d;
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.BUTT);p.setColor(0xff22d3ee);p.setStrokeWidth(1*d);
   int cols=Math.max(1,Math.round(x1-x0));
   float span=Math.max(1f,waveMaxDb-waveFloorDb);float barW=1.6f*d;
   for(int i=0;i<cols;i+=Math.max(1,(int)(2.6f*d))){long ms=(long)((x1-(x0+i))/(x1-x0)*waveMs);if(ms<0||ms>waveMs)continue;int wi=(int)Math.min(wave.length-1,ms/20);float db=wave[wi];float v=Math.max(0f,Math.min(1f,(db-waveFloorDb)/span));v=(float)Math.pow(v,0.8f);float hh=Math.max(0.5f*d,amp*v);c.drawRect(x0+i,mid-hh,x0+i+barW,mid+hh,p);}
   p.setStrokeWidth(1*d);
   p.setStyle(Paint.Style.FILL);   /* the waveform leaves the paint on STROKE, which outlined every row below it */
   if(clipVol<0.999f){float ly=mid+amp*(1-clipVol*2)+amp;if(ly<wTop)ly=wTop;if(ly>wBot)ly=wBot;p.setColor(0xffffd54f);p.setStrokeWidth(1.4f*d);c.drawLine(x0,ly,x1,ly,p);}
  }
  p.setColor(0xff16202c);c.drawRect(x0,aTop,x1,aBot,p);
  if(!audioName.isEmpty()){long ae=Math.max(100,Math.min(audioMs>0?audioMs:duration,duration-audioStartMs));float ax0=x(audioStartMs),ax1=x(audioStartMs+ae);rf.set(ax0,aTop+2*d,ax1,aBot-2*d);p.setColor(0xff0e7490);c.drawRoundRect(rf,6*d,6*d,p);p.setColor(0xffffffff);p.setTextSize(11*d);p.setTextAlign(Paint.Align.CENTER);String al="♪ "+audioName;float acx=Math.max(ax0,x0)+(Math.min(ax1,w)-Math.max(ax0,x0))/2f;float aw=p.measureText(al);if(aw>Math.min(ax1,w)-Math.max(ax0,x0)-8*d&&aw>0)p.setTextSize(Math.max(8*d,11*d*(Math.min(ax1,w)-Math.max(ax0,x0)-8*d)/aw));c.drawText(al,acx,aBot-6*d,p);p.setTextAlign(Paint.Align.LEFT);}
  else{
   /* This row is the music row, so it talks about music. Whether the clip itself carries sound belongs to the
      sound row above it — one sentence was doing both jobs in the wrong row. */
   rf.set(x0+2*d,aTop+2*d,x1-2*d,aBot-2*d);p.setColor(0xff22303f);c.drawRoundRect(rf,6*d,6*d,p);
   String music=waveState==0?"بيقرا الصوت…":"مفيش موسيقى مضافة";
   rowText(c,music,(Math.max(x0,0)+Math.min(x1,w))/2f,aBot-6*d,Math.min(x1,w)-Math.max(x0,0)-12*d,11*d,0xff9fb0c6);
  }
  /* The sound row says the clip has no sound where the waveform would be, instead of leaving an empty band. */
  if(waveState==2&&(wave==null||wave.length==0)){
   rowText(c,"المقطع مافيهوش صوت",(Math.max(x0,0)+Math.min(x1,w))/2f,(wTop+wBot)/2f+2.5f*d,Math.min(x1,w)-Math.max(x0,0)-10*d,8*d,0xfff0a6a6);
  }
  /* Sound effects: a mark on the audio row at the exact moment each one plays. Without it the panel could
     say "2" while the timeline looked empty, which reads as "it was not saved". */
  for(long st:sfxMs){
   float mx=x(Math.max(0,Math.min(duration,st)));
   if(mx<x0-2*d||mx>x1+2*d)continue;
   p.setColor(0xff22d3ee);c.drawRect(mx-1.5f*d,wTop+2*d,mx+1.5f*d,wBot-2*d,p);
   rf.set(mx-4*d,wTop+1*d,mx+4*d,wTop+7*d);c.drawRoundRect(rf,2*d,2*d,p);
  }
  for(int li=0;li<lanes.size();li++){
    float rowTop=laneTop()+li*laneRowH(),rowBot=rowTop+16*d;
    p.setColor(0xff16202c);c.drawRect(x0,rowTop,x1,rowBot,p);
    VideoLanes.Lane lane=lanes.get(li);
    long[] sp=lane.span(laneBaseMs);
    float oa=x(sp[0]),ob=x(sp[1]);
    if(oa<x0)oa=x0;if(ob>x1)ob=x1;if(ob<oa+18*d)ob=Math.min(x1,oa+18*d);
    rf.set(oa+1.5f*d,rowTop+1.5f*d,Math.max(ob,oa+18*d),rowBot-1.5f*d);
    p.setColor(LANE_COLORS[li%LANE_COLORS.length]);c.drawRoundRect(rf,4*d,4*d,p);
    p.setColor(0xffffffff);p.setTextSize(10*d);p.setTextAlign(Paint.Align.LEFT);
    c.drawText("مسار "+ar(String.valueOf(li+1)),oa+6*d,rowBot-5*d,p);p.setTextAlign(Paint.Align.LEFT);
  }
  p.setColor(0xff16202c);c.drawRect(x0,tTop,x1,tBot,p);
  for(long[] h2:holes){float hx0=x(h2[0]),hx1=x(h2[1]);p.setColor(0xcc0f172a);c.drawRect(hx0,top,hx1,bot,p);p.setColor(0xffef4444);p.setStrokeWidth(2*d);c.drawLine(hx0,top,hx1,bot,p);c.drawLine(hx0,bot,hx1,top,p);c.drawRect(hx0-d,top,hx0+d,bot,p);c.drawRect(hx1-d,top,hx1+d,bot,p);}
  for(long sp2:splits){float sx=x(sp2);p.setColor(0xff0f172a);c.drawRect(sx-2.5f*d,top-4*d,sx+2.5f*d,bot+4*d,p);p.setColor(0xffffffff);c.drawRect(sx-0.75f*d,top-4*d,sx+0.75f*d,bot+4*d,p);}
  if(cueSpans!=null)for(int i=0;i<cueSpans.length;i++){long a2=cueBase+cueSpans[i][0],b2=cueBase+cueSpans[i][1];
    if(b2<=a2)continue;float cx0=x(a2),cx1=x(b2);rf.set(cx0,tTop+2*d,Math.max(cx1,cx0+16*d),tBot-2*d);
    p.setColor(0xff8b5cf6);c.drawRoundRect(rf,5*d,5*d,p);p.setColor(0xffffffff);p.setTextSize(10*d);c.drawText("كابشن",cx0+4*d,tBot-8*d,p);}
  if(titleA>=0&&titleB>titleA){float tx0=x(Math.max(0,titleA)),tx1=x(Math.min(duration,titleB));rf.set(tx0,tTop+2*d,Math.max(tx1,tx0+22*d),tBot-2*d);p.setColor(0xff7c3aed);c.drawRoundRect(rf,6*d,6*d,p);p.setColor(0xffffffff);p.setTextSize(11*d);c.drawText("نص",tx0+6*d,tBot-8*d,p);}
  /* Row names, drawn on the strip itself: the rows are the timeline's structure, and with no name on them a
     person has to guess which band is the clip's picture, which is its own sound, and which is music. The name
     goes in the empty margin left of the strip, which at zoom 1 is always there; zoomed in, where the strip
     covers that margin, it becomes a small badge on the row's left edge. Canvas only: no row moves, no height
     changes, nothing the layout or the tests depend on. */
  rowLabel(c,top,bot,"فيديو",srcSize);
  rowLabel(c,wTop,wBot,"صوت","");
  rowLabel(c,aTop,aBot,"موسيقى",audioMs>0?clockMs(audioMs):"");
  rowLabel(c,tTop,tBot,"نص",cueSpans==null||cueSpans.length==0?"":cueSpans.length+" كابشن");
  baseDirty=false;
 }
 /** Centred text inside a row that shrinks until it fits: a sentence that runs past its row is unreadable. */
 private void rowText(Canvas c,String text,float cx,float baseline,float maxW,float size,int color){
  if(maxW<=0)return;
  p.setTypeface(Typeface.DEFAULT);p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);p.setColor(color);
  float tw=p.measureText(text);
  if(tw>maxW&&tw>0)p.setTextScaleX(Math.max(0.45f,maxW/tw));
  c.drawText(text,cx,baseline,p);
  p.setTextScaleX(1f);p.setTextAlign(Paint.Align.LEFT);
 }

 /** One row's name, in the margin left of the strip; a small badge on the row's left edge when there is no room.
   The name ends clear of the start handle, which is drawn over that margin and would otherwise hide its first
   letter, and it is squeezed horizontally rather than dropped when the margin is narrow. Canvas only. */
 private void rowLabel(Canvas c,float rowTop,float rowBot,String name,String detail){
  float size=8*d,cy=(rowTop+rowBot)/2f;
  /* A row that carries a detail line (the picture's size, the music's length) puts the name above it and
     the detail under, in the same margin: the row says what it is without taking a pixel from the strip. */
  boolean two=detail!=null&&!detail.isEmpty()&&(rowBot-rowTop)>=14*d;
  float base=two?cy-size*0.15f:cy+size*0.36f;
  /* The handle now sits beside the strip (7 dp gap + 14 dp wide + 4 dp of air), so the name has to clear
     that whole block, not just the strip edge. */
  float right=x(0)-25*d,avail=right-2*d;
  p.setStyle(Paint.Style.FILL);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(size);
  float tw=p.measureText(name);
  /* A name squeezed past three quarters of its width stops being readable, and one squeezed to the floor
     ran off the screen edge and lost its first letter. Past that point the name goes on the row instead. */
  if(avail>18*d&&tw<=avail*1.33f){
   p.setTextScaleX(tw>avail?avail/tw:1f);
   p.setTextAlign(Paint.Align.RIGHT);p.setColor(0xff94a3b8);c.drawText(name,right,base,p);
  }else{
   float tw2=p.measureText(name),lx=2*d;
   rf.set(lx,cy-size*0.95f,lx+tw2+6*d,cy+size*0.95f);p.setColor(0xcc0f172a);c.drawRoundRect(rf,3*d,3*d,p);
   p.setTextAlign(Paint.Align.RIGHT);p.setColor(0xffe2e8f0);c.drawText(name,lx+tw2+3*d,base,p);
  }
  if(two){
   float ds=6.5f*d;
   p.setTextSize(ds);p.setTextAlign(Paint.Align.RIGHT);p.setColor(0xff7c8ba0);
   float dw=p.measureText(detail);
   p.setTextScaleX(dw>avail?Math.max(0.5f,avail/dw):1f);
   c.drawText(detail,right,base+size*0.95f,p);
  }
  p.setTextScaleX(1f);p.setTextAlign(Paint.Align.LEFT);p.setTypeface(Typeface.DEFAULT);p.setColor(0xff94a3b8);
 }
 /** How close a touch has to be to a trim handle to grab it instead of moving the playhead. A finger that
   lands on a handle must never make the playhead jump to the end of the strip. */
 /* The grab area is centred on the handle as it is drawn (7 dp clear of the strip, 14 dp wide), and it stays
    outside the strip: a finger landing on the first frame must scrub, not grab the handle. */
 static final int HANDLE_TOUCH_DP = 12;
 @Override public boolean onTouchEvent(MotionEvent e){
  if(duration<=0||!isEnabled())return false;
  /* Only two fingers go to the pinch detector. It answers true for a plain down as well, and letting it see
     a one-finger touch swallowed the tap, so the playhead stopped following the finger (run 51099200803). */
  if(e.getPointerCount()>=2){
   scaleDetector.onTouchEvent(e);
   float ax=avgX(e);
   if(pinchX>-1e8f&&e.getActionMasked()==MotionEvent.ACTION_MOVE)panBy(ax-pinchX);
   pinchX=ax;
   scrubbing=false;dragging=0;laneDrag=-1;cueDrag=-1;txDrag=false;auDrag=false;
   return true;
  }
  if(e.getActionMasked()==MotionEvent.ACTION_POINTER_UP)pinchX=-1e8f;
  float ex=e.getX();
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:{
    if(inTitleRow(e.getY())){
      int ci=cueAt(ex);
      if(ci>=0){cueDrag=ci;cueDragStart=cueSpans[ci][0];txDragX=ex;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);return true;}
      if(titleA>=0){txDrag=true;txDragX=ex;txDragStart=titleA;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);return true;}
    }
    int li=laneRowAt(e.getY());
    if(li>=0){laneDrag=li;laneDragX=ex;laneDragStart=lanes.get(li).startMs;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);return true;}
    if(!audioName.isEmpty()&&inAudioRow(e.getY())){auDrag=true;auDragX=ex;auDragStart=audioStartMs;if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);return true;}
    float ds=Math.abs(ex-(x(startMs)-14*d)),de=Math.abs(ex-(x(endMs)+14*d));
    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
    lastX=ex;
    if(Math.min(ds,de)<=HANDLE_TOUCH_DP*d){dragging=ds<=de?1:2;return true;}
    scrubbing=true;
    /* A touch on the strip puts the playhead where the finger is. Without this the head only ever moved by
       the distance of a drag, measured from wherever it already was: a tap at 3 s left it at 0, and a 90 px
       drag from the middle landed at 400 ms instead of 2400 (device runs, 22 Dec). */
    playMs=Math.max(0,Math.min(duration,ms(ex)));
    lastX=ex;
    invalidate();
    if(scrub!=null)scrub.onScrub(playMs);
    return true;}
   case MotionEvent.ACTION_MOVE:{
    if(laneDrag>=0){VideoLanes.Lane lane=lanes.get(laneDrag);
      long q=LaneGap.clampStart(laneDragStart+(long)((ex-laneDragX)/ppm()),laneBaseMs,lane.lenMs);
      if(q!=lane.startMs){lanes.set(laneDrag,lane.movedTo(q,laneBaseMs));baseDirty=true;invalidate();}return true;}
    /* The title's timing is measured from the selection, so its block must stay inside the selection:
       pushed past it, the export reads a start after the end and refuses to run. */
    if(cueDrag>=0){long len=Math.max(100,cueSpans[cueDrag][1]-cueSpans[cueDrag][0]);
      long q=cueDragStart+(long)((ex-txDragX)/ppm());q=Math.max(0,Math.min(Math.max(0,duration-cueBase-len),q));
      if(q!=cueSpans[cueDrag][0]){cueSpans[cueDrag][0]=q;cueSpans[cueDrag][1]=q+len;baseDirty=true;invalidate();}return true;}
    if(txDrag){long len=Math.max(100,titleB-titleA);long lo=startMs,hi=Math.max(startMs,endMs-len);
      long q=txDragStart+(long)((ex-txDragX)/ppm());q=Math.max(lo,Math.min(hi,q));if(q!=titleA){long shift=q-titleA;titleA=q;titleB=q+len;baseDirty=true;invalidate();}return true;}
    if(auDrag){long len=Math.max(100,Math.min(audioMs>0?audioMs:duration,duration-auDragStart));long q=LaneGap.clampStart(audioStartMs+(long)((ex-auDragX)/ppm()),duration,len);if(q!=audioStartMs){audioStartMs=q;baseDirty=true;invalidate();}return true;}
    /* The time axis runs left to right (x(ms)=left()+ms*ppm()), so a finger moving right must add to the
       playhead. It subtracted, and every drag longer than the current position clamped to 0: a 529 px drag
       from 7.5 s on a 30 s clip landed at 0 (run 52281410930, clock 00:00 / 00:30, position 0). */
    if(scrubbing){long q=Math.max(0,Math.min(duration,Math.round(playMs+(ex-lastX)/ppm())));lastX=ex;playMs=q;invalidate();if(scrub!=null)scrub.onScrub(q);return true;}
    long t=ms(ex);
    if(dragging==1)startMs=Math.min(t,endMs-MIN_MS);else if(dragging==2)endMs=Math.max(t,startMs+MIN_MS);else return false;
    startMs=Math.max(0,startMs);endMs=Math.min(duration,endMs);
    /* The playhead travels with the edge being dragged, like CapCut: the frame under the finger is the frame
       the cut lands on, and the clock agrees with the badge instead of showing an unrelated moment. */
    playMs=dragging==1?startMs:endMs;
    invalidate();if(scrub!=null)scrub.onScrub(playMs);if(listener!=null)listener.onChanged(startMs,endMs,dragging==1,false);return true;}
   case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:{
    pinchX=-1e8f;
    /* Take the release point too: the last move event can sit a few pixels behind the finger, and the
       block would land short of where it was dropped. */
    if(cueDrag>=0){int ci=cueDrag;cueDrag=-1;long len=Math.max(100,cueSpans[ci][1]-cueSpans[ci][0]);
      long q=cueDragStart+(long)((ex-txDragX)/ppm());q=Math.max(0,Math.min(Math.max(0,duration-cueBase-len),q));
      cueSpans[ci][0]=q;cueSpans[ci][1]=q+len;baseDirty=true;invalidate();
      if(cueMover!=null)cueMover.onCueMoved(ci,q);return true;}
    if(txDrag){txDrag=false;long len=Math.max(100,titleB-titleA);long lo=startMs,hi=Math.max(startMs,endMs-len);
      long q=txDragStart+(long)((ex-txDragX)/ppm());q=Math.max(lo,Math.min(hi,q));if(q!=titleA){titleA=q;titleB=q+len;baseDirty=true;invalidate();}
      if(titleMover!=null)titleMover.onTitleMoved(titleA);return true;}
    if(auDrag){auDrag=false;if(audioMover!=null)audioMover.onAudioMoved(audioStartMs);return true;}
    if(laneDrag>=0){int li=laneDrag;laneDrag=-1;if(laneMover!=null)laneMover.onLaneMoved(li,lanes.get(li).startMs);return true;}
    if(scrubbing){scrubbing=false;if(scrubEnd!=null)scrubEnd.onScrubEnd(playMs);return true;}
    boolean s=dragging==1;boolean was=dragging!=0;dragging=0;if(was&&listener!=null)listener.onChanged(startMs,endMs,s,true);return was;}
  }
  return false;
 }
}
