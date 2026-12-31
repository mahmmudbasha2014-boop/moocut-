package com.mahmoud.videoeditor;
/** Pure validation shared by UI and command-line tests. All times are milliseconds. */
public final class TrimRange {
 public final long startMs, endMs;
 private TrimRange(long s, long e) { startMs=s; endMs=e; }
 public static TrimRange parse(String start, String end, long durationMs) {
  double s=Double.parseDouble(normalize(start)), e=Double.parseDouble(normalize(end));
  if(Double.isNaN(s)||Double.isInfinite(s)||Double.isNaN(e)||Double.isInfinite(e)||s<0||e<=s||e*1000>durationMs+1)
   throw new IllegalArgumentException("invalid range");
  long sm=Math.round(s*1000), em=Math.min(durationMs,Math.round(e*1000));
  if(em-sm<100) throw new IllegalArgumentException("clip too short");
  return new TrimRange(sm,em);
 }
 static String normalize(String v) {
  StringBuilder b=new StringBuilder();
  for(char c:v.trim().toCharArray()) { int d=Character.digit(c,10); b.append(d>=0?(char)('0'+d):c=='.'||c==','||c=='\u066B'?'.':c); }
  return b.toString();
 }
}
