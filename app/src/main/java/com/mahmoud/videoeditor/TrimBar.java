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
 public void setScrubListener(Scrub s){scrub=s;}
 public void setThumbs(Bitmap[] t){thumbs=t;invalidate();}
 public TrimBar(Context c){super(c);}
 public void setListener(Listener l){listener=l;}
 public void setDuration(long ms){thumbs=null;duration=ms;startMs=0;endMs=ms;playMs=-1;invalidate();}
 public void setRange(long s,long e){if(duration<=0)return;startMs=Math.max(0,Math.min(s,duration));endMs=Math.max(startMs+1,Math.min(e,duration));invalidate();}
 private java.util.List<long[]> holes=new java.util.ArrayList<>(); private long titleA=-1,titleB=-1;
 public void setHoles(java.util.List<long[]> h){holes=new java.util.ArrayList<>(h);invalidate();}
 public void setTitleSpan(long a,long b){titleA=a;titleB=b;invalidate();}
 private java.util.List<Long> splits=new java.util.ArrayList<>(); private long segA=-1,segB=-1;
 public void setSplits(java.util.List<Long> l){splits=new java.util.ArrayList<>(l);invalidate();}
 public void setSegment(long a,long b){segA=a;segB=b;invalidate();}
 public void setPlayhead(long ms){playMs=ms;invalidate();}
 public long startMs(){return startMs;}public long endMs(){return endMs;}
 private float ppm(){return 36*d/1000f;}
 private float x(long ms){return getWidth()/2f+(ms-Math.max(0,playMs))*ppm();}
 private long ms(float x){return Math.max(0,Math.min(duration,Math.round(Math.max(0,playMs)+(x-getWidth()/2f)/ppm())));}
 private float lastX;
 @Override protected void onMeasure(int w,int h){setMeasuredDimension(View.getDefaultSize(0,w),(int)(108*d));}
 @Override protected void onDraw(Canvas c){
  float top=26*d,bot=getHeight()-26*d;
  if(duration<=0)return;
  float a=x(startMs),b=x(endMs),x0=x(0),x1=x(duration);
  p.setStyle(Paint.Style.FILL);p.setColor(0xff1e293b);c.drawRect(x0,top,x1,bot,p);
  p.setColor(0xff94a3b8);p.setTextSize(10*d);
  for(long t=0;t<=duration;t+=1000){float tx=x(t);if(tx<-20*d||tx>getWidth()+20*d)continue;boolean five=t%5000==0;c.drawRect(tx-0.5f*d,five?14*d:19*d,tx+0.5f*d,24*d,p);if(five)c.drawText((t/60000)+":"+String.format("%02d",(t/1000)%60),tx+3*d,13*d,p);}
  if(thumbs!=null&&thumbs.length>0){float tw=(x1-x0)/thumbs.length;Rect dst=new Rect();for(int i=0;i<thumbs.length;i++){if(thumbs[i]==null)continue;dst.set(Math.round(x0+i*tw),(int)top,Math.round(x0+(i+1)*tw),(int)bot);c.drawBitmap(thumbs[i],null,dst,null);}
   p.setColor(0xaa0f172a);c.drawRect(x0,top,a,bot,p);c.drawRect(b,top,x1,bot,p);}else{p.setColor(0xff2c5f5b);c.drawRect(a,top,b,bot,p);}
  p.setColor(0xffffffff);p.setStrokeWidth(2*d);c.drawLine(a,top,b,top,p);c.drawLine(a,bot,b,bot,p);
  RectF r=new RectF();float hw=14*d;
  r.set(a-hw,top-2*d,a,bot+2*d);c.drawRoundRect(r,4*d,4*d,p);
  r.set(b,top-2*d,b+hw,bot+2*d);c.drawRoundRect(r,4*d,4*d,p);
  p.setColor(0xff0f172a);float cy=(top+bot)/2;c.drawRect(a-hw/2-d,cy-8*d,a-hw/2+d,cy+8*d,p);c.drawRect(b+hw/2-d,cy-8*d,b+hw/2+d,cy+8*d,p);
  for(long[] h:holes){float hx0=x(h[0]),hx1=x(h[1]);p.setColor(0xcc0f172a);c.drawRect(hx0,top,hx1,bot,p);p.setColor(0xffef4444);p.setStrokeWidth(2*d);c.drawLine(hx0,top,hx1,bot,p);c.drawLine(hx0,bot,hx1,top,p);c.drawRect(hx0-d,top,hx0+d,bot,p);c.drawRect(hx1-d,top,hx1+d,bot,p);}
  if(segA>=0&&segB>segA){float sx0=x(segA),sx1=x(segB);p.setStyle(Paint.Style.STROKE);p.setColor(0xff22d3ee);p.setStrokeWidth(3*d);c.drawRect(sx0+1.5f*d,top+1.5f*d,sx1-1.5f*d,bot-1.5f*d,p);p.setStyle(Paint.Style.FILL);}
  for(long sp:splits){float sx=x(sp);p.setColor(0xff0f172a);c.drawRect(sx-2.5f*d,top-4*d,sx+2.5f*d,bot+4*d,p);p.setColor(0xffffffff);c.drawRect(sx-0.75f*d,top-4*d,sx+0.75f*d,bot+4*d,p);}
  if(titleA>=0&&titleB>titleA){float tx0=x(Math.max(0,titleA)),tx1=x(Math.min(duration,titleB));float ty=bot+6*d;RectF tr=new RectF(tx0,ty,tx1,ty+16*d);p.setColor(0xff7c3aed);c.drawRoundRect(tr,5*d,5*d,p);p.setColor(0xffffffff);p.setTextSize(11*d);c.drawText("نص",tx0+6*d,ty+12*d,p);}
  p.setColor(0xffffffff);float px=getWidth()/2f;c.drawRect(px-d,4*d,px+d,getHeight()-2*d,p);
 }
 @Override public boolean onTouchEvent(MotionEvent e){
  if(duration<=0||!isEnabled())return false;
  float ex=e.getX();
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:{
    float ds=Math.abs(ex-(x(startMs)-7*d)),de=Math.abs(ex-(x(endMs)+7*d));
    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
    lastX=ex;
    if(Math.min(ds,de)<=24*d){dragging=ds<=de?1:2;return true;}
    scrubbing=true;return true;}
   case MotionEvent.ACTION_MOVE:{
    if(scrubbing){long q=Math.max(0,Math.min(duration,Math.round(Math.max(0,playMs)-(ex-lastX)/ppm())));lastX=ex;playMs=q;invalidate();if(scrub!=null)scrub.onScrub(q);return true;}
    long t=ms(ex);
    if(dragging==1)startMs=Math.min(t,endMs-MIN_MS);else if(dragging==2)endMs=Math.max(t,startMs+MIN_MS);else return false;
    startMs=Math.max(0,startMs);endMs=Math.min(duration,endMs);
    invalidate();if(listener!=null)listener.onChanged(startMs,endMs,dragging==1,false);return true;}
   case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:{if(scrubbing){scrubbing=false;return true;}
    boolean s=dragging==1;boolean was=dragging!=0;dragging=0;if(was&&listener!=null)listener.onChanged(startMs,endMs,s,true);return was;}
  }
  return false;
 }
}
