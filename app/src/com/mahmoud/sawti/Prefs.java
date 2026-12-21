package com.mahmoud.sawti;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    private final SharedPreferences sp;
    public Prefs(Context c) { sp = c.getSharedPreferences("sawti", Context.MODE_PRIVATE); }

    public String server() { return sp.getString("server", TtsClient.DEFAULT_HOST); }
    public void setServer(String v) { sp.edit().putString("server", v).apply(); }
    public String lang() { return sp.getString("lang", "ar"); }
    public void setLang(String v) { sp.edit().putString("lang", v).apply(); }
    public float temp() { return sp.getFloat("temp", 0.70f); }
    public void setTemp(float v) { sp.edit().putFloat("temp", v).apply(); }
    public String activeVoice() { return sp.getString("voice", "me"); }
    public void setActiveVoice(String v) { sp.edit().putString("voice", v).apply(); }
    public boolean cloneEnabled() { return sp.getBoolean("clone", false); }
    public void setCloneEnabled(boolean v) { sp.edit().putBoolean("clone", v).apply(); }
    public boolean seenIntro() { return sp.getBoolean("intro", false); }
    public void setSeenIntro() { sp.edit().putBoolean("intro", true).apply(); }
}
