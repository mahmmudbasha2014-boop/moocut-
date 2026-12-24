package com.mahmoud.videoeditor;

import java.util.List;

/**
 * A value that changes over time: a small list of keys (milliseconds, value) and the arithmetic to read
 * the value at any moment.
 *
 * <p>This is the base the animation work stands on. Speed on a clip, a transition between two clips and
 * a per-lane control all need a number that is not fixed, and all of them read it from here, so the
 * preview and the export cannot disagree about what the value was at a given frame.
 *
 * <p>Kept free of Android types so the arithmetic is tested without a screen.
 */
public final class Keyframes {
  private Keyframes(){}

  /** How the value travels between two keys. */
  public enum Ease {
    /** A straight line. */
    LINEAR,
    /** Slow leaving the first key, slow arriving at the next: the default a person expects to see. */
    IN_OUT
  }

  public static final class Key {
    public final long tMs;
    public final float v;
    public Key(long tMs,float v){this.tMs=tMs;this.v=v;}
  }

  public static boolean isEmpty(List<Key> keys){return keys==null||keys.isEmpty();}

  public static long firstMs(List<Key> keys){return isEmpty(keys)?0:keys.get(0).tMs;}

  public static long lastMs(List<Key> keys){return isEmpty(keys)?0:keys.get(keys.size()-1).tMs;}

  /** Adds a key. A key already on that millisecond is replaced, not duplicated. */
  public static void add(List<Key> keys,long tMs,float v){
    int at=indexOf(keys,tMs);
    if(at>=0){keys.set(at,new Key(tMs,v));return;}
    int i=0;
    while(i<keys.size()&&keys.get(i).tMs<tMs)i++;
    keys.add(i,new Key(tMs,v));
  }

  public static void remove(List<Key> keys,long tMs){
    int at=indexOf(keys,tMs);
    if(at>=0)keys.remove(at);
  }

 /** Where the key at this millisecond sits in the list, or -1 when there is none. */
  public static int indexOf(List<Key> keys,long tMs){
    for(int i=0;i<keys.size();i++)if(keys.get(i).tMs==tMs)return i;
    return -1;
  }

  /** The keys as one line, "500:0.5;3000:1.5", so a project file can carry them. Values are written in
   *  plain ASCII digits whatever the phone's language is: a project saved on an Arabic phone must read back
   *  on any phone, and a comma decimal separator would turn one key into two. */
  public static String toText(List<Key> keys){
    if(isEmpty(keys))return "";
    StringBuilder sb=new StringBuilder();
    for(Key k:keys){
      if(sb.length()>0)sb.append(';');
      sb.append(k.tMs).append(':').append(new java.math.BigDecimal(Float.toString(k.v)).stripTrailingZeros().toPlainString());
    }
    return sb.toString();
  }

  /** Reads what {@link #toText} wrote. A line it cannot read gives back the keys it could read, not an
   *  exception: a project that opens with its text and most of its movement is better than one that
   *  refuses to open. */
  public static java.util.List<Key> fromText(String text){
    java.util.List<Key> out=new java.util.ArrayList<>();
    if(text==null||text.isEmpty())return out;
    for(String part:text.split(";")){
      int c=part.indexOf(':');
      if(c<=0||c==part.length()-1)continue;
      try{
        long t=Long.parseLong(part.substring(0,c).trim());
        float v=Float.parseFloat(part.substring(c+1).trim());
        add(out,t,v);
      }catch(NumberFormatException ignored){}
    }
    return out;
  }

  /**
   * The value at a moment. Before the first key and after the last one the value is held, not
   * extrapolated: a lane that is invisible stays invisible until its next key says otherwise.
   */
  public static float valueAt(List<Key> keys,long tMs,Ease ease){
    if(isEmpty(keys))return 0f;
    if(tMs<=keys.get(0).tMs)return keys.get(0).v;
    int n=keys.size();
    if(tMs>=keys.get(n-1).tMs)return keys.get(n-1).v;
    for(int i=0;i<n-1;i++){
      Key a=keys.get(i),b=keys.get(i+1);
      if(tMs<a.tMs||tMs>b.tMs)continue;
      long span=b.tMs-a.tMs;
      if(span<=0)return b.v;
      float u=(tMs-a.tMs)/(float)span;
      if(ease==Ease.IN_OUT)u=u*u*(3f-2f*u);
      return a.v+(b.v-a.v)*u;
    }
    return keys.get(n-1).v;
  }
}
