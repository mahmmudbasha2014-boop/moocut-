package com.mahmoud.videoeditor;
import java.util.*;
/** Pure helper: the pieces of [startMs,endMs] that remain after removing holes (all source-time ms). */
public final class Segments {
 private Segments(){}
 public static List<long[]> keep(long startMs,long endMs,List<long[]> holes){
  List<long[]> hs=new ArrayList<>();
  for(long[] h:holes){long a=Math.max(startMs,h[0]),b=Math.min(endMs,h[1]);if(b>a)hs.add(new long[]{a,b});}
  Collections.sort(hs,(x,y)->Long.compare(x[0],y[0]));
  List<long[]> out=new ArrayList<>();long cur=startMs;
  for(long[] h:hs){if(h[0]>cur)out.add(new long[]{cur,h[0]});cur=Math.max(cur,h[1]);}
  if(endMs>cur)out.add(new long[]{cur,endMs});
  List<long[]> res=new ArrayList<>();for(long[] s:out)if(s[1]-s[0]>=100)res.add(s);
  return res;
 }
 /** If positionMs lies inside a hole, returns the hole end, else positionMs. */
 public static long skip(long positionMs,List<long[]> holes){long p=positionMs;boolean moved=true;while(moved){moved=false;for(long[] h:holes)if(p>=h[0]&&p<h[1]){p=h[1];moved=true;}}return p;}
 /** Union of two hole lists: sorted, overlapping and touching runs joined, empty runs dropped. */
 public static List<long[]> merge(List<long[]> a,List<long[]> b){
  List<long[]> all=new ArrayList<>();
  if(a!=null)for(long[] h:a)if(h!=null)all.add(h);
  if(b!=null)for(long[] h:b)if(h!=null)all.add(h);
  Collections.sort(all,(x,y)->Long.compare(x[0],y[0]));
  List<long[]> out=new ArrayList<>();
  for(long[] h:all){
   if(h[1]<=h[0])continue;
   if(!out.isEmpty()&&h[0]<=out.get(out.size()-1)[1]){
    long[] last=out.get(out.size()-1);
    if(h[1]>last[1])last[1]=h[1];
   }else out.add(new long[]{h[0],h[1]});
  }
  return out;
 }
 public static long total(List<long[]> segs){long t=0;for(long[] s:segs)t+=s[1]-s[0];return t;}
}
