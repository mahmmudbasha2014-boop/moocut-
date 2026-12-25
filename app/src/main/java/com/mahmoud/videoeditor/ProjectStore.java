package com.mahmoud.videoeditor;

import android.content.Context;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import org.json.JSONArray;
import org.json.JSONObject;

/** Projects on disk: one small JSON file per project, so an edit can be reopened later. */
final class ProjectStore {
  static final class Project {
    String id = "";
    String name = "";
    String uri = "";
    String musicUri = "";
    /** Where the music block starts on the timeline. */
    long musicStartMs = 0;
    /** The video lanes above the base clip, in the order the strip draws them. */
    final ArrayList<VideoLanes.Lane> lanes = new ArrayList<>();
    long updatedAt;
    long durationMs;
    long startMs;
    long endMs;
    final ArrayList<Long> splits = new ArrayList<>();
    final ArrayList<long[]> holes = new ArrayList<>();
    final ArrayList<Long> order = new ArrayList<>();
    final ArrayList<long[]> cues = new ArrayList<>();
    final ArrayList<String> cueText = new ArrayList<>();
    int opacityPct = 100;
    int featherPct = 30;
    int maskScalePct = 100;
    boolean bgOn = false;
    int bgColorPos = 0;
    int bgTolPct = 35;
    boolean bgPersonOn = false;
    int musicVolPos = 1;
    int fadePos = 0;
    int filterPos = 0;
    int adjB = 0, adjC = 0, adjS = 100;
    int fitPos = 0;
    int transitionPos = 0, transitionMs = 500;
    int maskPos = 0;
    /** The caption language: 0 Arabic (the default), 1 English, 2 let the recogniser decide. */
    int asrLangPos = 0;
    int speedPos = 1;
    int volPos = 2;
    int ratioPos = 0;
    int rotPos = 0;
    int qualPos = 0;
    int fpsPos = 0;
    int qualLevel = 0;
    int titleSize = 1;
    int titleColor = 0;
    int titlePos = 0;
    String titleText = "";
    String titleStart = "0";
    String titleEnd = "";
    boolean titleBg = true;
    String titlePlaceKeys = "";
    String titleScaleKeys = "";
    String titleAlphaKeys = "";
    String maskFeatherKeys = "";
    String maskScaleKeys = "";
    String chromaTolKeys = "";
    String clipsJson = "";
    String stickersJson = "";

    JSONObject toJson() throws Exception {
      JSONObject o = new JSONObject();
      o.put("id", id);
      o.put("name", name);
      o.put("uri", uri);
      o.put("musicUri", musicUri);
      o.put("musicStartMs", musicStartMs);
      JSONArray la = new JSONArray();
      for (VideoLanes.Lane l : lanes) {
        la.put(new JSONObject().put("u", l.uri).put("s", l.startMs).put("l", l.lenMs).put("i", l.inMs));
      }
      o.put("lanes", la);
      o.put("updatedAt", updatedAt);
      o.put("durationMs", durationMs);
      o.put("startMs", startMs);
      o.put("endMs", endMs);
      JSONArray sp = new JSONArray();
      for (Long v : splits) sp.put(v);
      o.put("splits", sp);
      JSONArray ho = new JSONArray();
      for (long[] h : holes) ho.put(new JSONArray().put(h[0]).put(h[1]));
      o.put("holes", ho);
      JSONArray or = new JSONArray();
      for (Long v : order) or.put(v);
      o.put("order", or);
      JSONArray cu = new JSONArray();
      for (int i = 0; i < cues.size(); i++) {
        cu.put(new JSONObject().put("s", cues.get(i)[0]).put("e", cues.get(i)[1]).put("t", cueText.get(i)));
      }
      o.put("cues", cu);
      o.put("cueAbs", 1);
      o.put("opacityPct", opacityPct);
      o.put("featherPct", featherPct);
      o.put("maskScalePct", maskScalePct);
      o.put("bgOn", bgOn);
      o.put("bgColorPos", bgColorPos);
      o.put("bgTolPct", bgTolPct);
      o.put("bgPersonOn", bgPersonOn);
      o.put("musicVolPos", musicVolPos);
      o.put("fadePos", fadePos);
      o.put("filterPos", filterPos);
      o.put("adjB", adjB);
      o.put("adjC", adjC);
      o.put("adjS", adjS);
      o.put("fitPos", fitPos);
      o.put("transitionPos", transitionPos);
      o.put("transitionMs", transitionMs);
      o.put("maskPos", maskPos);
      o.put("asrLangPos", asrLangPos);
      o.put("speedPos", speedPos);
      o.put("volPos", volPos);
      o.put("ratioPos", ratioPos);
      o.put("rotPos", rotPos);
      o.put("qualPos", qualPos);
      o.put("fpsPos", fpsPos);
      o.put("qualLevel", qualLevel);
      o.put("titleSize", titleSize);
      o.put("titleColor", titleColor);
      o.put("titlePos", titlePos);
      o.put("titleText", titleText);
      o.put("titleStart", titleStart);
      o.put("titleEnd", titleEnd);
      o.put("titleBg", titleBg);
      o.put("titlePlaceKeys", titlePlaceKeys);
      o.put("titleScaleKeys", titleScaleKeys);
      o.put("titleAlphaKeys", titleAlphaKeys);
      o.put("maskFeatherKeys", maskFeatherKeys);
      o.put("maskScaleKeys", maskScaleKeys);
      o.put("chromaTolKeys", chromaTolKeys);
      o.put("clips", clipsJson);
      o.put("stickers", stickersJson);
      return o;
    }

    /** Cue times used to be stored relative to the range the captions were made for, and every open
        rebased them to the saved trim start. Old projects keep exactly that timing, once; new ones are
        already absolute, so a trim can never move a caption again. */
    static long[] absoluteCue(long[] cue, long savedStartMs, boolean alreadyAbsolute) {
      if (alreadyAbsolute) return cue;
      return new long[] {savedStartMs + cue[0], savedStartMs + cue[1]};
    }

    static Project fromJson(JSONObject o) throws Exception {
      Project p = new Project();
      p.id = o.optString("id");
      p.name = o.optString("name");
      p.uri = o.optString("uri");
      p.musicUri = o.optString("musicUri", "");
      p.musicStartMs = o.optLong("musicStartMs", 0);
      JSONArray la = o.optJSONArray("lanes");
      if (la != null) {
        for (int i = 0; i < la.length(); i++) {
          JSONObject l = la.getJSONObject(i);
          String u = l.optString("u", "");
          if (u.isEmpty()) continue;
          p.lanes.add(new VideoLanes.Lane(u, l.optLong("s"), l.optLong("l"), l.optLong("i")));
        }
      } else {
        // a project written before the lane list existed kept one overlay in its own keys
        String u = o.optString("overlayUri", "");
        if (!u.isEmpty()) {
          p.lanes.add(new VideoLanes.Lane(u, o.optLong("overlayStartMs"), o.optLong("overlayLenMs"),
                  o.optLong("overlayInMs")));
        }
      }
      p.updatedAt = o.optLong("updatedAt");
      p.durationMs = o.optLong("durationMs");
      p.startMs = o.optLong("startMs");
      p.endMs = o.optLong("endMs", p.durationMs);
      JSONArray sp = o.optJSONArray("splits");
      if (sp != null) for (int i = 0; i < sp.length(); i++) p.splits.add(sp.getLong(i));
      JSONArray ho = o.optJSONArray("holes");
      if (ho != null)
        for (int i = 0; i < ho.length(); i++)
          p.holes.add(new long[] {ho.getJSONArray(i).getLong(0), ho.getJSONArray(i).getLong(1)});
      JSONArray or = o.optJSONArray("order");
      if (or != null) for (int i = 0; i < or.length(); i++) p.order.add(or.getLong(i));
      JSONArray cu = o.optJSONArray("cues");
      boolean cueAbs = o.optInt("cueAbs", 0) == 1;
      if (cu != null)
        for (int i = 0; i < cu.length(); i++) {
          JSONObject c = cu.getJSONObject(i);
          p.cues.add(absoluteCue(new long[] {c.optLong("s"), c.optLong("e")}, p.startMs, cueAbs));
          p.cueText.add(c.optString("t"));
        }
      p.opacityPct = o.optInt("opacityPct", 100);
      p.featherPct = o.optInt("featherPct", 30);
      p.maskScalePct = o.optInt("maskScalePct", 100);
      p.bgOn = o.optBoolean("bgOn", false);
      p.bgColorPos = o.optInt("bgColorPos", 0);
      p.bgTolPct = o.optInt("bgTolPct", 35);
      p.bgPersonOn = o.optBoolean("bgPersonOn", false);
      p.musicVolPos = o.optInt("musicVolPos", 1);
      p.fadePos = o.optInt("fadePos", 0);
      p.filterPos = o.optInt("filterPos");
      p.adjB = o.optInt("adjB", 0);
      p.adjC = o.optInt("adjC", 0);
      p.adjS = o.optInt("adjS", 100);
      p.fitPos = o.optInt("fitPos", 0);
      p.transitionPos = o.optInt("transitionPos", 0);
      p.transitionMs = o.optInt("transitionMs", 500);
      p.maskPos = o.optInt("maskPos");
      p.asrLangPos = o.optInt("asrLangPos", 0);
      p.speedPos = o.optInt("speedPos", 1);
      p.volPos = o.optInt("volPos", 2);
      p.ratioPos = o.optInt("ratioPos");
      p.rotPos = o.optInt("rotPos");
      p.qualPos = o.optInt("qualPos", 2);
      p.fpsPos = o.optInt("fpsPos");
      p.qualLevel = o.optInt("qualLevel");
      p.titleSize = o.optInt("titleSize", 1);
      p.titleColor = o.optInt("titleColor");
      p.titlePos = o.optInt("titlePos");
      p.titleText = o.optString("titleText", "");
      p.titleStart = o.optString("titleStart", "0");
      p.titleEnd = o.optString("titleEnd", "");
      p.titleBg = o.optBoolean("titleBg", true);
      p.titlePlaceKeys = o.optString("titlePlaceKeys", "");
      p.titleScaleKeys = o.optString("titleScaleKeys", "");
      p.titleAlphaKeys = o.optString("titleAlphaKeys", "");
      p.maskFeatherKeys = o.optString("maskFeatherKeys", "");
      p.maskScaleKeys = o.optString("maskScaleKeys", "");
      p.chromaTolKeys = o.optString("chromaTolKeys", "");
      p.clipsJson = o.optString("clips", "");
      p.stickersJson = o.optString("stickers", "");
      return p;
    }
  }

  static File dir(Context context) {
    File d = new File(context.getFilesDir(), "projects");
    if (!d.isDirectory()) d.mkdirs();
    return d;
  }

  /**
   * Write the project through a temporary file, keep the last good copy as .json.bak, then rename
   * the temporary file into place. A kill or a full disk in the middle of a save then leaves the
   * previous project intact instead of a half-written file that cannot be opened.
   */
  static void save(Context context, Project p) {
    File tmp = null;
    try {
      p.updatedAt = System.currentTimeMillis();
      File d = dir(context);
      File f = new File(d, p.id + ".json");
      tmp = new File(d, p.id + ".json.tmp");
      try (FileOutputStream out = new FileOutputStream(tmp)) {
        out.write(p.toJson().toString().getBytes("UTF-8"));
        out.getFD().sync();
      }
      if (f.isFile() && f.length() > 0) {
        File bak = new File(d, p.id + ".json.bak");
        if (bak.exists()) bak.delete();
        f.renameTo(bak);
      }
      if (!tmp.renameTo(f)) throw new java.io.IOException("rename failed");
      tmp = null;
    } catch (Exception ignored) {
      // A failed save must never break editing.
    } finally {
      if (tmp != null) tmp.delete();
    }
  }

  /** Read one project file, or null when it is missing or damaged. */
  private static Project read(File f) {
    if (f == null || !f.isFile()) return null;
    try (FileInputStream in = new FileInputStream(f)) {
      ByteArrayOutputStream buffer = new ByteArrayOutputStream();
      byte[] b = new byte[8192];
      int n;
      while ((n = in.read(b)) > 0) buffer.write(b, 0, n);
      return Project.fromJson(new JSONObject(new String(buffer.toByteArray(), "UTF-8")));
    } catch (Exception ignored) {
      return null;
    }
  }

  static ArrayList<Project> list(Context context) {
    ArrayList<Project> out = new ArrayList<>();
    File[] files = dir(context).listFiles();
    if (files == null) return out;
    for (File f : files) {
      if (!f.getName().endsWith(".json")) continue;
      Project p = read(f);
      if (p == null) {
        // A save that was cut short: fall back to the copy we kept before it.
        File bak = new File(f.getParentFile(), f.getName() + ".bak");
        p = read(bak);
        if (p != null) {
          f.delete();
          bak.renameTo(f);
        }
      }
      if (p != null) out.add(p);
    }
    Collections.sort(out, (a, b) -> Long.compare(b.updatedAt, a.updatedAt));
    return out;
  }

  static void delete(Context context, String id) {
    File d = dir(context);
    new File(d, id + ".json").delete();
    new File(d, id + ".json.bak").delete();
    new File(d, id + ".json.tmp").delete();
  }

  private ProjectStore() {}
}
