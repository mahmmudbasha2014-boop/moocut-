package com.mahmoud.sawti;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public final class VoiceLibrary {

    public static class Voice {
        public String id;
        public String name;
        public File file;
        public boolean builtin;
        public int seconds;
        public Voice(String id, String name, File file, boolean builtin) {
            this.id = id; this.name = name; this.file = file; this.builtin = builtin;
        }
    }

    private static final String[][] PRESETS = {
            {"preset_1", "صوت جاهز ١"},
            {"preset_2", "صوت جاهز ٢"},
            {"preset_3", "صوت جاهز ٣"}
    };

    public static File dir(Context c) {
        File d = new File(c.getFilesDir(), "voices");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static void installPresets(Context c) {
        for (String[] p : PRESETS) {
            File f = new File(dir(c), p[0] + ".wav");
            if (f.exists() && f.length() > 1000) continue;
            try {
                WavIO.copyFile(c.getAssets().open("voices/" + p[0] + ".wav"), f);
            } catch (Exception ignored) {}
        }
    }

    public static List<Voice> list(Context c) {
        List<Voice> out = new ArrayList<Voice>();
        File mine = new File(dir(c), "me.wav");
        if (mine.exists() && mine.length() > 1000) {
            Voice v = new Voice("me", "صوتي", mine, false);
            out.add(v);
        }
        for (String[] p : PRESETS) {
            File f = new File(dir(c), p[0] + ".wav");
            if (f.exists() && f.length() > 1000) out.add(new Voice(p[0], p[1], f, true));
        }
        // any extra voices the user recorded later
        File d = dir(c);
        File[] files = d.listFiles();
        if (files != null) {
            for (File f : files) {
                String n = f.getName();
                if (!n.endsWith(".wav")) continue;
                String id = n.substring(0, n.length() - 4);
                if (id.equals("me")) continue;
                boolean known = false;
                for (String[] p : PRESETS) if (p[0].equals(id)) known = true;
                for (Voice v : out) if (v.id.equals(id)) known = true;
                if (!known) out.add(new Voice(id, "تسجيل " + id, f, false));
            }
        }
        return out;
    }

    public static Voice get(Context c, String id) {
        for (Voice v : list(c)) if (v.id.equals(id)) return v;
        List<Voice> all = list(c);
        return all.isEmpty() ? null : all.get(0);
    }

    public static File saveMine(Context c, short[] data, int rate) throws Exception {
        File f = new File(dir(c), "me.wav");
        WavIO.write(f, data, rate);
        return f;
    }

    public static File saveReference(Context c, String id, short[] data, int rate) throws Exception {
        File f = new File(dir(c), id + ".wav");
        WavIO.write(f, data, rate);
        return f;
    }

    public static void delete(Context c, String id) {
        File f = new File(dir(c), id + ".wav");
        if (f.exists()) f.delete();
    }

    public static int seconds(File f) {
        try {
            WavIO.Audio a = WavIO.read(f);
            return a.seconds();
        } catch (Exception e) {
            return 0;
        }
    }
}
